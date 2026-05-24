package com.example.order_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OrderResponseDto {

    private Long orderId;
    private String product;
    private Double price;
    private UserResponseDto user;
}
