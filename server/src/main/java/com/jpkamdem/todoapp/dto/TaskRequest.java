package com.jpkamdem.todoapp.dto;

import com.jpkamdem.todoapp.model.TaskStatus;

/**
 * Payload for creating or updating a task.
 * {@code status} is optional: defaults to not_completed on creation, unchanged on update.
 */
public record TaskRequest(String title, String content, TaskStatus status) {
}