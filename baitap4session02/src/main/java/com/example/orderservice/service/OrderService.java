package com.example.orderservice.service;

import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    public OrderResponse getById(long id) {
        return orders.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                "Order với ID " + id + " không tồn tại trên hệ thống!"));
    }
}
