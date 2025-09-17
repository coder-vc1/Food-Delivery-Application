package com.foodDelivery.dto;


import com.foodDelivery.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderResponseDto {

  private Long id;
  private String customerName;
  private List<OrderItemDto> items;
  private BigDecimal totalAmount;
  private LocalDateTime orderTime;
  private LocalDateTime updatedTime;
  private OrderStatus orderStatus;
}
