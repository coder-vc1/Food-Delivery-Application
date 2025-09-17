package com.foodDelivery.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "app.queue")
@Data
@Component
public class QueueConfigProperties {

  /**
   * Enable or disable queue processing
   */
  private boolean enabled = true;

  /**
   * Queue processing delay in milliseconds
   */
  private long processingDelay = 2000;

  /**
   * Queue status logging interval in milliseconds
   */
  private long statusLogInterval = 30000;
}
