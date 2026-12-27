package com.samuelgarrote.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskRequest(
    @NotBlank(message = "Title is required") @Size(max = 255, message = "Title is too long") String title,
    @NotNull(message = "Project is required") Long projectId) {
}
