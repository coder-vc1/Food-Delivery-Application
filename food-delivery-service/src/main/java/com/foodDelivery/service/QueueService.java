package com.foodDelivery.service;

import com.foodDelivery.config.QueueConfigProperties;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class QueueService {

  private final BlockingQueue<Long> orderProcessingQueue = new LinkedBlockingQueue<>();
  private final QueueConfigProperties queueConfig;

  public void sendOrderForProcessing(Long orderId) {
    if (!queueConfig.isEnabled()) {
      log.warn("Queue processing is disabled");
      return;
    }

    try {
      orderProcessingQueue.offer(orderId);
      log.info("Order {} sent to processing queue", orderId);
    } catch (Exception e) {
      log.error("Failed to send order {} to processing queue", orderId, e);
      throw new RuntimeException("Failed to queue order for processing", e);
    }
  }

  // Fixed: Use poll with timeout instead of blocking take()
  public Long receiveOrderForProcessing() {
    try {
      return orderProcessingQueue.poll(1, TimeUnit.SECONDS); // Non-blocking with 1-second timeout
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log.error("Interrupted while waiting for order from queue", e);
      return null;
    }
  }

  public int getQueueSize() {
    return orderProcessingQueue.size();
  }
}