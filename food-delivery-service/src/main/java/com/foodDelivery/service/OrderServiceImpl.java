package com.foodDelivery.service;

import com.foodDelivery.dto.OrderItemDto;
import com.foodDelivery.dto.OrderRequestDto;
import com.foodDelivery.dto.OrderResponseDto;
import com.foodDelivery.entity.Order;
import com.foodDelivery.entity.OrderItem;
import com.foodDelivery.enums.OrderStatus;
import com.foodDelivery.exception.InvalidOrderException;
import com.foodDelivery.exception.OrderNotFoundException;
import com.foodDelivery.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

  private final OrderRepository orderRepository;
  private final QueueService queueService;

  @Override
  @Transactional
  public OrderResponseDto createOrder(OrderRequestDto orderRequest) {
    log.info("Creating new order for customer: {}", orderRequest.getCustomerName());

    // Validate total amount
    BigDecimal calculatedTotal = calculateTotalAmount(orderRequest.getItems());
    if (calculatedTotal.compareTo(orderRequest.getTotalAmount()) != 0) {
      throw new InvalidOrderException("Total amount mismatch. Expected: " + calculatedTotal +
          ", Provided: " + orderRequest.getTotalAmount());
    }

    // Create order entity
    Order order = Order.builder()
        .customerName(orderRequest.getCustomerName())
        .totalAmount(orderRequest.getTotalAmount())
        .orderStatus(OrderStatus.PENDING)
        .build();

    // Create order items
    List<OrderItem> orderItems = orderRequest.getItems().stream()
        .map(itemDto -> OrderItem.builder()
            .itemName(itemDto.getItemName())
            .quantity(itemDto.getQuantity())
            .price(itemDto.getPrice())
            .order(order)
            .build())
        .collect(Collectors.toList());

    order.setItems(orderItems);

    // Save order
    Order savedOrder = orderRepository.save(order);
    log.info("Order created successfully with ID: {}", savedOrder.getId());

    // Send to queue for asynchronous processing
    queueService.sendOrderForProcessing(savedOrder.getId());

    return mapToResponseDto(savedOrder);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<OrderResponseDto> getAllOrders(Pageable pageable) {
    log.info("Fetching all orders with pagination: page={}, size={}",
        pageable.getPageNumber(), pageable.getPageSize());

    return orderRepository.findAll(pageable)
        .map(this::mapToResponseDto);
  }

  @Override
  @Transactional(readOnly = true)
  public OrderResponseDto getOrderById(Long orderId) {
    log.info("Fetching order by ID: {}", orderId);

    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

    return mapToResponseDto(order);
  }

  @Override
  @Transactional
  public OrderResponseDto updateOrderStatus(Long orderId, OrderStatus newStatus) {
    log.info("Updating order status for ID: {} to {}", orderId, newStatus);

    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));

    order.setOrderStatus(newStatus);
    Order updatedOrder = orderRepository.save(order);

    log.info("Order status updated successfully for ID: {}", orderId);
    return mapToResponseDto(updatedOrder);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<OrderResponseDto> getOrdersByStatus(OrderStatus status, Pageable pageable) {
    log.info("Fetching orders by status: {}", status);

    return orderRepository.findByOrderStatusOrderByOrderTimeDesc(status, pageable)
        .map(this::mapToResponseDto);
  }

  @Override
  @Transactional(readOnly = true)
  public Page<OrderResponseDto> getOrdersByCustomerName(String customerName, Pageable pageable) {
    log.info("Fetching orders by customer name: {}", customerName);

    return orderRepository.findByCustomerNameContainingIgnoreCaseOrderByOrderTimeDesc(customerName,
            pageable)
        .map(this::mapToResponseDto);
  }

  private BigDecimal calculateTotalAmount(List<OrderItemDto> items) {
    return items.stream()
        .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  private OrderResponseDto mapToResponseDto(Order order) {
    List<OrderItemDto> itemDtos = order.getItems().stream()
        .map(item -> {
          OrderItemDto dto = new OrderItemDto();
          dto.setItemName(item.getItemName());
          dto.setQuantity(item.getQuantity());
          dto.setPrice(item.getPrice());
          return dto;
        })
        .collect(Collectors.toList());

    return OrderResponseDto.builder()
        .id(order.getId())
        .customerName(order.getCustomerName())
        .items(itemDtos)
        .totalAmount(order.getTotalAmount())
        .orderTime(order.getOrderTime())
        .updatedTime(order.getUpdatedTime())
        .orderStatus(order.getOrderStatus())
        .build();
  }
}
