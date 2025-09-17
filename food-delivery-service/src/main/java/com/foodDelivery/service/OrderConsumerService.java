package com.foodDelivery.service;

import com.foodDelivery.config.QueueConfigProperties;
import com.foodDelivery.enums.OrderStatus;
import com.foodDelivery.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderConsumerService {

  private final QueueService queueService;
  private final OrderRepository orderRepository;
  private final QueueConfigProperties queueConfig;

  // Process orders every 2 seconds (configurable)
  @Scheduled(fixedDelayString = "${app.queue.processing-delay:2000}")
  public void processOrders() {
    if (!queueConfig.isEnabled()) {
      return; // Skip processing if queue is disabled
    }

    try {
      Long orderId = queueService.receiveOrderForProcessing();
      if (orderId != null) {
        processOrder(orderId);
      }
    } catch (Exception e) {
      log.error("Error processing order from queue", e);
    }
  }

  private void processOrder(Long orderId) {
    log.info("Processing order: {}", orderId);

    try {
      // Simulate order processing time
      Thread.sleep(1000); // Reduced to 1 second

      // Update order status to PROCESSED
      orderRepository.findById(orderId).ifPresentOrElse(order -> {
        order.setOrderStatus(OrderStatus.PROCESSED);
        orderRepository.save(order);
        log.info("Order {} successfully processed", orderId);
      }, () -> log.warn("Order {} not found for processing", orderId));

    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.warn("Order processing interrupted for order: {}", orderId);
    } catch (Exception e) {
      log.error("Failed to process order: {}", orderId, e);
    }
  }

  @Scheduled(fixedRateString = "${app.queue.status-log-interval:30000}")
  public void logQueueStatus() {
    if (!queueConfig.isEnabled()) {
      return;
    }

    int queueSize = queueService.getQueueSize();
    if (queueSize > 0) {
      log.info("Orders in processing queue: {}", queueSize);
    }
  }
}