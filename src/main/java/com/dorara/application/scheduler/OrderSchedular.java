package com.dorara.application.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.dorara.application.service.OrderService;

@Component
public class OrderSchedular {
	
	private OrderService orderService;
	
	public OrderSchedular(OrderService orderService) {
		this.orderService = orderService;
	}
	@Scheduled(fixedRateString = "${scheduler.order-check-interval}")
	public void cancelUnpaidOrders() {
		System.out.println("Running Schedular...");
		
		orderService.cancelUnpaidOrders();
	}
}
