package com.foodDelivery.repository;

import com.foodDelivery.entity.Order;
import com.foodDelivery.enums.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

  Page<Order> findByOrderStatusOrderByOrderTimeDesc(OrderStatus status, Pageable pageable);

  Page<Order> findByCustomerNameContainingIgnoreCaseOrderByOrderTimeDesc(
      String customerName, Pageable pageable);

  @Query("SELECT o FROM Order o WHERE o.orderTime BETWEEN :startTime AND :endTime ORDER BY o.orderTime DESC")
  Page<Order> findOrdersByTimeRange(
      @Param("startTime") LocalDateTime startTime,
      @Param("endTime") LocalDateTime endTime,
      Pageable pageable);

  List<Order> findByOrderStatusAndOrderTimeBefore(OrderStatus status, LocalDateTime before);

  @Query("SELECT COUNT(o) FROM Order o WHERE o.orderStatus = :status")
  long countByOrderStatus(@Param("status") OrderStatus status);
}
