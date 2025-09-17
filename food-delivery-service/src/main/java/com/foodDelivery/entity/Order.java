package com.foodDelivery.entity;


import com.foodDelivery.enums.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "orders", indexes = {
    @Index(name = "idx_customer_name", columnList = "customer_name"),
    @Index(name = "idx_order_status", columnList = "order_status"),
    @Index(name = "idx_order_time", columnList = "order_time")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(unique = true, nullable = false)
  private Long id;

  @Column(name = "customer_name", nullable = false, length = 100)
  private String customerName;

  @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
  private BigDecimal totalAmount;

  @CreationTimestamp
  @Column(name = "order_time", nullable = false)
  private LocalDateTime orderTime;

  @UpdateTimestamp
  @Column(name = "updated_time")
  private LocalDateTime updatedTime;

  @Enumerated(EnumType.STRING)
  @Column(name = "order_status", nullable = false, length = 20)
  private OrderStatus orderStatus;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  private List<OrderItem> items;

  @PrePersist
  protected void onCreate() {
    if (orderStatus == null) {
      orderStatus = OrderStatus.PENDING;
    }
  }
}