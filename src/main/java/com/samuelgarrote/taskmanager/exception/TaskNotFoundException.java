package com.samuelgarrote.taskmanager.exception;

public class TaskNotFoundException extends RuntimeException {
  public TaskNotFoundException() {
    super("Task not found");
  }
}
