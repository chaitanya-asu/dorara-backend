package com.dorara.application.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dorara.application.dto.OrderRequest;
import com.dorara.application.dto.OrderResponse;
import com.dorara.application.entity.Order;
import com.dorara.application.service.InvoiceService;
import com.dorara.application.service.OrderService;
import com.razorpay.RazorpayException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final InvoiceService invoiceService;

    public OrderController(OrderService orderService, InvoiceService invoiceService) {
        this.orderService = orderService;
        this.invoiceService = invoiceService;
    }

    @PostMapping
    public Order createOrder(@RequestBody OrderRequest request,
                             Authentication authentication) {

        String email = authentication.getName();

        return orderService.createOrder(request, email);
    }
    
    @GetMapping("/my")
    public List<Order> getMyOrders(Authentication authentication) {
        String email = authentication.getName();
        return orderService.getUserOrders(email);
    }
    
    @GetMapping("/admin")
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }
    
    @PutMapping("/{id}/status")
    public Order updateStatus(@PathVariable Long id,
                             @RequestParam String status) {
        return orderService.updateStatus(id, status);
    }
    
 // ✅ 1. CHECKOUT (create order + razorpay order)
    @PostMapping("/checkout")
    public OrderResponse checkout(@RequestParam String email) throws RazorpayException {
        return orderService.checkOut(email);
    }

    // ✅ 2. VERIFY PAYMENT
    @PostMapping("/verify")
    public String verifyPayment(@RequestBody Map<String, String> data) {

        orderService.verifyPayment(
                data.get("razorpayOrderId"),
                data.get("razorpayPaymentId"),
                data.get("signature")
        );

        return "Payment verified successfully";
    }
    
    @PostMapping("/payment-failed")
    public String paymentFailed(@RequestBody Map<String, String> data) {

        orderService.handlePaymentFailure(data.get("razorpayOrderId"));

        return "Payment marked as FAILED";
    }
    
    @PostMapping("/{id}/refund")
    public String refund(@PathVariable Long id) throws Exception {
        orderService.refundOrder(id);
        return "Refund processed successfully";
    }
    
    @GetMapping("/{id}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long id) {

        byte[] pdf = invoiceService.generateInvoice(id);

        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "attachment; filename=invoice_" + id + ".pdf")
                .body(pdf);
    }
}