package com.example.order_service.controller;

import com.example.order_service.client.UserClient;
import com.example.order_service.dto.response.OrderResponseDto;
import com.example.order_service.dto.response.UserResponseDto;
import com.example.order_service.model.Order;
import com.example.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository repo;

    private final UserClient client;

    @GetMapping("/{orderId}")
    public OrderResponseDto getOrderById(@PathVariable Long orderId) {

        Order order = repo.findById(orderId).orElseThrow();

        UserResponseDto user = client.getUserById(order.getUserId());

        return new OrderResponseDto(order.getId(), order.getProduct(), order.getPrice(), user);
    }

    @PostMapping
    public Order create(@RequestBody Order order) {

        return repo.save(order);
    }

    @GetMapping
    public List<Order> getAllOrders() {

        return repo.findAll();
    }
}
