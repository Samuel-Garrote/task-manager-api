package com.samuelgarrote.taskmanager.messaging;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class TaskEventProducer {
  private final KafkaTemplate<String, TaskCreatedEvent> kafkaTemplate;

  TaskEventProducer(KafkaTemplate<String, TaskCreatedEvent> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  public void publishTaskCreated(TaskCreatedEvent event) {
    kafkaTemplate.send("task-created", event);
  }
}
