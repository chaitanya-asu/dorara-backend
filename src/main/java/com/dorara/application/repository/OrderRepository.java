package com.dorara.application.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dorara.application.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
	List<Order> findByUserEmail(String email);
	Optional<Order> findByRazorpayOrderId(String razorpayOrderId);
	List<Order> findByPaymentStatus(String status);
}