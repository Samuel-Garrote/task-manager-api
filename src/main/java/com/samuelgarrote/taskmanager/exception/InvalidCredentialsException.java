package com.samuelgarrote.taskmanager.exception;

public class InvalidCredentialsException extends RuntimeException {
  public InvalidCredentialsException() {
    super("Incorrect username or password");
  }
}
