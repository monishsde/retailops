package com.retailops.order.controller;


import com.retailops.order.dto.OrderResponse;
import com.retailops.order.dto.PlaceOrderRequest;
import com.retailops.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public OrderResponse placeOrder(
            @Valid @RequestBody PlaceOrderRequest request) {

        String customerEmail = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return orderService.placeOrder(request, customerEmail);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrderById(@PathVariable Long id) {

        String customerEmail = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return orderService.getOrderForCustomer(id, customerEmail);
    }

    @GetMapping("/my")
    public List<OrderResponse> getMyOrders() {

        String customerEmail = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return orderService.getMyOrders(customerEmail);
    }

    @PatchMapping("/{id}/cancel")
    public OrderResponse cancelOrder(@PathVariable Long id) {

        String customerEmail = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return orderService.cancelOrder(id, customerEmail);
    }

}