package com.retailops.order.service;

import com.retailops.common.exception.ProductNotFoundException;
import com.retailops.order.dto.OrderItemResponse;
import com.retailops.order.entity.OrderStatus;
import com.retailops.order.exception.OrderNotFoundException;
import com.retailops.order.repository.OrderRepository;
import com.retailops.customer.repository.CustomerRepository;
import com.retailops.product.repository.ProductRepository;

import com.retailops.customer.entity.Customer;
import com.retailops.customer.exception.CustomerNotFoundException;
import com.retailops.order.dto.PlaceOrderRequest;
import com.retailops.order.dto.OrderResponse;
import com.retailops.order.entity.Order;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import com.retailops.order.entity.OrderItem;
import com.retailops.order.dto.OrderItemRequest;
import com.retailops.product.entity.Product;
import com.retailops.common.exception.InsufficientStockException;

import java.math.BigDecimal;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public OrderResponse placeOrder(
            PlaceOrderRequest request,
            String customerEmail) {

        // Find the customer
        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found"
                ));

        // Create a new order
        Order order = new Order();
        order.setCustomer(customer);
        order.setTotalAmount(BigDecimal.ZERO);

        for (OrderItemRequest itemRequest : request.getItems()) {

            Product product = productRepository.findByIdWithLock(
                    itemRequest.getProductId()
            ).orElseThrow(() -> new ProductNotFoundException(
                    "Product not found with id: " + itemRequest.getProductId()
            ));

            if (!product.getActive()) {
                throw new ProductNotFoundException(
                        "Product is not available: " + product.getName()
                );
            }

            if (product.getQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: " + product.getName()
                );
            }

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(product.getPrice());

            order.getItems().add(orderItem);

            // Calculate item total
            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            order.setTotalAmount(order.getTotalAmount().add(itemTotal));


            product.setQuantity(
                    product.getQuantity() - itemRequest.getQuantity()
            );
        }

        Order savedOrder = orderRepository.save(order);

        return mapToOrderResponse(savedOrder);

    }

    private OrderResponse mapToOrderResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setId(order.getId());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());

        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(item -> {
                    OrderItemResponse itemResponse = new OrderItemResponse();

                    itemResponse.setProductId(item.getProduct().getId());
                    itemResponse.setProductName(item.getProduct().getName());
                    itemResponse.setQuantity(item.getQuantity());
                    itemResponse.setPrice(item.getPrice());

                    return itemResponse;
                })
                .toList();

        response.setItems(itemResponses);

        return response;
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderForCustomer(Long orderId, String customerEmail) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with id: " + orderId
                ));


        System.out.println("Order customer: "
                + order.getCustomer().getEmail());

        System.out.println("Logged-in customer: " + customerEmail);

        if (!order.getCustomer().getEmail().equals(customerEmail)) {
            throw new AccessDeniedException(
                    "You are not allowed to access this order"
            );
        }

        return mapToOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String customerEmail) {

        return orderRepository.findByCustomerEmail(customerEmail)
                .stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public OrderResponse cancelOrder(Long orderId, String customerEmail) {

        // 1. Find the order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with id: " + orderId
                ));

        // 2. Verify order ownership
        if (!order.getCustomer().getEmail().equals(customerEmail)) {
            throw new AccessDeniedException(
                    "You are not allowed to cancel this order"
            );
        }

        // 3. Check order status
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending orders can be cancelled"
            );
        }

        // 4. Restore product stock
        for (OrderItem item : order.getItems()) {

            Product product = productRepository.findByIdWithLock(
                    item.getProduct().getId()
            ).orElseThrow(() -> new ProductNotFoundException(
                    "Product not found with id: " + item.getProduct().getId()
            ));

            product.setQuantity(
                    product.getQuantity() + item.getQuantity()
            );
        }

        // 4. Update order status
        order.setStatus(OrderStatus.CANCELLED);

        // 5. Return updated order
        return mapToOrderResponse(order);
    }


}
