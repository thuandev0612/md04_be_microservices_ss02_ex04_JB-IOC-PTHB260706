package com.example.orderservice.repository;

import com.example.orderservice.dto.OrderResponse;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {
    private final JdbcClient jdbc;

    public OrderRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<OrderResponse> findById(long id) {
        return jdbc.sql("SELECT id, order_number FROM public.orders WHERE id = :id")
                .param("id", id)
                .query((row, index) -> new OrderResponse(row.getLong("id"), row.getString("order_number")))
                .optional();
    }
}
