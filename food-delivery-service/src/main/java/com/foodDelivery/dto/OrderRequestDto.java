package com.foodDelivery.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class OrderRequestDto {

  @NotBlank(message = "Customer name is required")
  @Size(min = 2, max = 100, message = "Customer name must be between 2 and 100 characters")
  private String customerName;

  @NotNull(message = "Items list is required")
  @NotEmpty(message = "At least one item is required")
  @Valid
  private List<OrderItemDto> items;

  @NotNull(message = "Total amount is required")
  @DecimalMin(value = "0.01", message = "Total amount must be greater than 0")
  @Digits(integer = 8, fraction = 2, message = "Total amount format is invalid")
  private BigDecimal totalAmount;
}
