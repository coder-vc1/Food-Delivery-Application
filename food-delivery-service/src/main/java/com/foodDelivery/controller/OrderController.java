package com.foodDelivery.controller;

import com.foodDelivery.dto.OrderRequestDto;
import com.foodDelivery.dto.OrderResponseDto;
import com.foodDelivery.dto.OrderStatusUpdateDto;
import com.foodDelivery.enums.OrderStatus;
import com.foodDelivery.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

  private final OrderService orderService;

  @PostMapping("/create-order")
  public ResponseEntity<OrderResponseDto> createOrder(
      @Valid @RequestBody OrderRequestDto orderRequest) {
    log.info("Received order creation request for customer: {}", orderRequest.getCustomerName());

    OrderResponseDto createdOrder = orderService.createOrder(orderRequest);
    return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
  }

  @GetMapping("/get-all-orders")
  public ResponseEntity<Page<OrderResponseDto>> getAllOrders(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(defaultValue = "orderTime") String sortBy,
      @RequestParam(defaultValue = "desc") String sortDir) {

    Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
    Pageable pageable = PageRequest.of(page, size, sort);

    Page<OrderResponseDto> orders = orderService.getAllOrders(pageable);
    return ResponseEntity.ok(orders);
  }

  @GetMapping("/{orderId}")
  public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable Long orderId) {
    log.info("Fetching order details for ID: {}", orderId);

    OrderResponseDto order = orderService.getOrderById(orderId);
    return ResponseEntity.ok(order);
  }

  @PutMapping("/{orderId}/status")
  public ResponseEntity<OrderResponseDto> updateOrderStatus(
      @PathVariable Long orderId,
      @Valid @RequestBody OrderStatusUpdateDto statusUpdate) {

    log.info("Updating order status for ID: {} to {}", orderId, statusUpdate.getOrderStatus());

    OrderResponseDto updatedOrder = orderService.updateOrderStatus(orderId,
        statusUpdate.getOrderStatus());
    return ResponseEntity.ok(updatedOrder);
  }

  @GetMapping("/status/{status}")
  public ResponseEntity<Page<OrderResponseDto>> getOrdersByStatus(
      @PathVariable OrderStatus status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {

    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "orderTime"));
    Page<OrderResponseDto> orders = orderService.getOrdersByStatus(status, pageable);
    return ResponseEntity.ok(orders);
  }

  @GetMapping("/customer/{customerName}")
  public ResponseEntity<Page<OrderResponseDto>> getOrdersByCustomerName(
      @PathVariable String customerName,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {

    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "orderTime"));
    Page<OrderResponseDto> orders = orderService.getOrdersByCustomerName(customerName, pageable);
    return ResponseEntity.ok(orders);
  }
}