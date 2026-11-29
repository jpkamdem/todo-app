package com.jpkamdem.todoapp.dto;

import java.time.Instant;
import java.util.UUID;

import com.jpkamdem.todoapp.model.Task;
import com.jpkamdem.todoapp.model.TaskStatus;

public record TaskResponse(
    UUID id,
    String title,
    String content,
    TaskStatus status,
    Instant createdAt,
    Instant updatedAt) {

  public static TaskResponse from(Task task) {
    return new TaskResponse(
        task.getId(),
        task.getTitle(),
        task.getContent(),
        task.getStatus(),
        task.getCreatedAt(),
        task.getUpdatedAt());
  }
}