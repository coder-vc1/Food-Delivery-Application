package com.foodDelivery.enums;

public enum OrderStatus {
  PENDING("Order is pending"),
  PROCESSING("Order is being processed"),
  PROCESSED("Order has been processed"),
  DELIVERED("Order has been delivered"),
  CANCELLED("Order has been cancelled");

  private final String description;

  OrderStatus(String description) {
    this.description = description;
  }

  public String getDescription() {
    return description;
  }
}