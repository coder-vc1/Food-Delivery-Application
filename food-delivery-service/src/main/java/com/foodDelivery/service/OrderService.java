package com.foodDelivery.service;

import com.foodDelivery.dto.OrderRequestDto;
import com.foodDelivery.dto.OrderResponseDto;
import com.foodDelivery.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {

  OrderResponseDto createOrder(OrderRequestDto orderRequest);

  Page<OrderResponseDto> getAllOrders(Pageable pageable);

  OrderResponseDto getOrderById(Long orderId);

  OrderResponseDto updateOrderStatus(Long orderId, OrderStatus newStatus);

  Page<OrderResponseDto> getOrdersByStatus(OrderStatus status, Pageable pageable);

  Page<OrderResponseDto> getOrdersByCustomerName(String customerName, Pageable pageable);
}