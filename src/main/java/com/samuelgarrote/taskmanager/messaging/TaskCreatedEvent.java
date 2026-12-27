package com.samuelgarrote.taskmanager.messaging;

public record TaskCreatedEvent(Long id, String title) {
}
