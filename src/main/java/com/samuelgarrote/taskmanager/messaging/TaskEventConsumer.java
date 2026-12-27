package com.samuelgarrote.taskmanager.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TaskEventConsumer {
  private static final Logger log = LoggerFactory.getLogger(TaskEventConsumer.class);

  @KafkaListener(topics = "task-created", groupId = "task-manager-group")
  public void consume(TaskCreatedEvent event) {
    log.info("Received event {}", event);
  }
}
