package com.dorara.application.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dorara.application.dto.OrderRequest;
import com.dorara.application.dto.OrderResponse;
import com.dorara.application.entity.Cart;
import com.dorara.application.entity.CartItem;
import com.dorara.application.entity.Order;
import com.dorara.application.entity.OrderItem;
import com.dorara.application.entity.Product;
import com.dorara.application.entity.User;
import com.dorara.application.repository.CartRepository;
import com.dorara.application.repository.OrderRepository;
import com.dorara.application.repository.ProductRepository;
import com.dorara.application.repository.UserRepository;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;
	private final CartRepository cartRepository;
	private final RazorpayService razorpayService;

	public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
			UserRepository userRepository, CartRepository cartRepository, RazorpayService razorpayService) {
		this.orderRepository = orderRepository;
		this.productRepository = productRepository;
		this.userRepository = userRepository;
		this.cartRepository = cartRepository;
		this.razorpayService = razorpayService;
	}
	
	@Value("${scheduler.order-expiry-seconds}")
	private long expirySeconds;

	private OrderResponse mapToResponse(Order order) {

		OrderResponse response = new OrderResponse();

		response.setId(order.getId());
		response.setTotalAmount(order.getTotalAmount());
		response.setStatus(order.getStatus());

		List<OrderResponse.Item> items = new ArrayList<>();

		for (OrderItem item : order.getItems()) {

			OrderResponse.Item dtoItem = new OrderResponse.Item();

			dtoItem.setProductId(item.getProduct().getId());
			dtoItem.setProductName(item.getProduct().getTitle());

			// 🔥 FULL IMAGE URL
			dtoItem.setImageUrl("http://localhost:8080/" + item.getProduct().getImageUrl());

			dtoItem.setQuantity(item.getQuantity());
			dtoItem.setPrice(item.getPrice());

			items.add(dtoItem);
		}

		response.setItems(items);

		return response;
	}

	public Order createOrder(OrderRequest request, String userEmail) {

		User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new RuntimeException("User not found"));

		Order order = new Order();
		order.setUser(user);
		order.setCreatedAt(LocalDateTime.now());
		order.setStatus("CREATED");

		List<OrderItem> orderItems = new ArrayList<>();
		double total = 0;

		for (OrderRequest.Item item : request.getItems()) {

			Product product = productRepository.findById(item.getProductId())
					.orElseThrow(() -> new RuntimeException("Product not found"));

			// 🔥 stock validation
			if (product.getStock() < item.getQuantity()) {
				throw new RuntimeException("Not enough stock for " + product.getTitle());
			}

			// 🔥 reduce stock
			product.setStock(product.getStock() - item.getQuantity());

			OrderItem orderItem = new OrderItem();
			orderItem.setOrder(order);
			orderItem.setProduct(product);
			orderItem.setQuantity(item.getQuantity());
			orderItem.setPrice(product.getPrice());

			total += product.getPrice() * item.getQuantity();

			orderItems.add(orderItem);
		}

		order.setItems(orderItems);
		order.setTotalAmount(total);

		return orderRepository.save(order);
	}

	public List<Order> getUserOrders(String email) {
		return orderRepository.findByUserEmail(email);
	}

	public List<Order> getAllOrders() {
		return orderRepository.findAll();
	}

	public Order updateStatus(Long orderId, String status) {

		Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));

		order.setStatus(status);

		return orderRepository.save(order);
	}

	public OrderResponse checkOut(String email) throws RazorpayException {

	    // 1. Get user
	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("User not found"));

	    // 2. Get cart
	    Cart cart = cartRepository.findByUserEmail(email)
	            .orElseThrow(() -> new RuntimeException("Cart is empty"));

	    if (cart.getItems().isEmpty()) {
	        throw new RuntimeException("Cart is empty");
	    }

	    // 3. Create order
	    Order order = new Order();
	    order.setUser(user);
	    order.setCreatedAt(LocalDateTime.now());
	    order.setStatus("PENDING"); // 🔥 important

	    List<OrderItem> orderItems = new ArrayList<>();
	    double total = 0;

	    // 4. Convert CartItems → OrderItems
	    for (CartItem cartItem : cart.getItems()) {

	        Product product = cartItem.getProduct();

	        // 🔥 STOCK CHECK
	        if (product.getStock() < cartItem.getQuantity()) {
	            throw new RuntimeException("Not enough stock for " + product.getTitle());
	        }

	        // 🔥 REDUCE STOCK
	        product.setStock(product.getStock() - cartItem.getQuantity());

	        // 🔥 CREATE ORDER ITEM
	        OrderItem orderItem = new OrderItem();
	        orderItem.setOrder(order);
	        orderItem.setProduct(product);
	        orderItem.setQuantity(cartItem.getQuantity());
	        orderItem.setPrice(product.getPrice());

	        total += product.getPrice() * cartItem.getQuantity();

	        orderItems.add(orderItem);
	    }

	    // 5. Set order data
	    order.setItems(orderItems);
	    order.setTotalAmount(total);

	    // 6. SAVE ORDER FIRST (needed for payment)
	    Order savedOrder = orderRepository.save(order);

	    // 🔥 7. CREATE RAZORPAY ORDER
	    com.razorpay.Order razorpayOrder = razorpayService.createRazorpayOrder(total);

	    String razorpayOrderId = razorpayOrder.get("id");

	    // 🔥 8. SAVE RAZORPAY ORDER ID
	    savedOrder.setRazorpayOrderId(razorpayOrderId);
	    savedOrder.setPaymentStatus("PENDING");

	    orderRepository.save(savedOrder);

	    // 🔥 9. CLEAR CART
	    cart.getItems().clear();
	    cartRepository.save(cart);

	    // 🔥 10. RETURN RESPONSE
	    OrderResponse response = mapToResponse(savedOrder);
	    response.setRazorpayOrderId(razorpayOrderId);
	    response.setAmount(total);

	    return response;
	}

	public void verifyPayment(String orderId, String paymentId, String signature) {

	    Order order = orderRepository.findByRazorpayOrderId(orderId)
	            .orElseThrow(() -> new RuntimeException("Order not found"));

	    boolean isValid = razorpayService.verifySignature(orderId, paymentId, signature);

	    if (!isValid) {

	        // 🔥 mark failure
	        order.setPaymentStatus("FAILED");
	        order.setStatus("CANCELLED");

	        // 🔥 restore stock
	        for (OrderItem item : order.getItems()) {
	            Product product = item.getProduct();
	            product.setStock(product.getStock() + item.getQuantity());
	        }

	        orderRepository.save(order);

	        throw new RuntimeException("Invalid payment signature");
	    }

	    // ✅ success case
	    order.setPaymentStatus("PAID");
	    order.setStatus("CONFIRMED");
	    order.setRazorpayPaymentId(paymentId);

	    orderRepository.save(order);
	}
	
	public void handlePaymentFailure(String razorpayOrderId) {

	    Order order = orderRepository.findByRazorpayOrderId(razorpayOrderId)
	            .orElseThrow(() -> new RuntimeException("Order not found"));

	    // ❌ prevent double execution
	    if ("FAILED".equals(order.getPaymentStatus())) {
	        return;
	    }

	    // 🔥 restore stock
	    for (OrderItem item : order.getItems()) {
	        Product product = item.getProduct();
	        product.setStock(product.getStock() + item.getQuantity());
	    }

	    // 🔥 update statuses
	    order.setPaymentStatus("FAILED");
	    order.setStatus("CANCELLED");

	    orderRepository.save(order);
	}
	private void cancelOrder(Order order) {

	    order.setPaymentStatus("FAILED");
	    order.setStatus("CANCELLED");

	    for (OrderItem item : order.getItems()) { // ✅ NOW WORKS
	        Product product = item.getProduct();
	        product.setStock(product.getStock() + item.getQuantity());
	    }

	    orderRepository.save(order);
	}
	
	@Transactional
	public void cancelUnpaidOrders() {

	    List<Order> pendingOrders = orderRepository.findByPaymentStatus("PENDING");

	    for (Order order : pendingOrders) {

	        if (order.getCreatedAt().isBefore(LocalDateTime.now().minusSeconds(expirySeconds))) {

	            cancelOrder(order);
	        }
	    }
	}
	
	@Transactional
	public void refundOrder(Long orderId) throws RazorpayException {

	    Order order = orderRepository.findById(orderId)
	            .orElseThrow(() -> new RuntimeException("Order not found"));

	    // 🔥 validation
	    if (!"PAID".equals(order.getPaymentStatus())) {
	        throw new RuntimeException("Only PAID orders can be refunded");
	    }

	    // 🔥 call Razorpay
	    Refund refund = razorpayService.createRefund(
	            order.getRazorpayPaymentId(),
	            order.getTotalAmount()
	    );

	    // 🔥 update DB
	    order.setRefundId(refund.get("id"));
	    order.setRefundStatus("REFUNDED");
	    order.setStatus("REFUNDED");

	    // 🔥 restore stock (optional business rule)
	    for (OrderItem item : order.getItems()) {
	        Product product = item.getProduct();
	        product.setStock(product.getStock() + item.getQuantity());
	    }

	    orderRepository.save(order);
	}
}