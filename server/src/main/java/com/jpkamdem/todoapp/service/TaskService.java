package com.jpkamdem.todoapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jpkamdem.todoapp.dto.TaskRequest;
import com.jpkamdem.todoapp.dto.TaskResponse;
import com.jpkamdem.todoapp.exception.ApiException;
import com.jpkamdem.todoapp.model.AppUser;
import com.jpkamdem.todoapp.model.Task;
import com.jpkamdem.todoapp.model.TaskStatus;
import com.jpkamdem.todoapp.repository.AppUserRepository;
import com.jpkamdem.todoapp.repository.TaskRepository;

import java.util.List;
import java.util.UUID;

/**
 * Every operation is scoped to the authenticated owner: a task that belongs
 * to someone else is reported as "not found" so its existence is not leaked.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

  private static final int MAX_TITLE_LENGTH = 255;
  private static final int MAX_CONTENT_LENGTH = 10_000;

  private final TaskRepository taskRepository;
  private final AppUserRepository appUserRepository;

  @Transactional(readOnly = true)
  public List<TaskResponse> findAll(UUID ownerId, TaskStatus status) {
    List<Task> tasks = (status == null)
        ? taskRepository.findAllByOwnerId(ownerId)
        : taskRepository.findAllByOwnerIdAndStatus(ownerId, status);
    return tasks.stream().map(TaskResponse::from).toList();
  }

  @Transactional(readOnly = true)
  public TaskResponse findById(UUID ownerId, UUID taskId) {
    return TaskResponse.from(getOwnedTaskOrThrow(ownerId, taskId));
  }

  public TaskResponse create(UUID ownerId, TaskRequest request) {
    validate(request);
    AppUser owner = appUserRepository.findById(ownerId)
        .orElseThrow(() -> ApiException.unauthorized("User no longer exists"));

    Task task = Task.builder()
        .owner(owner)
        .title(request.title().trim())
        .content(request.content())
        .status(request.status() != null ? request.status() : TaskStatus.not_completed)
        .build();
    return TaskResponse.from(taskRepository.save(task));
  }

  public TaskResponse update(UUID ownerId, UUID taskId, TaskRequest request) {
    validate(request);
    Task task = getOwnedTaskOrThrow(ownerId, taskId);

    task.setTitle(request.title().trim());
    task.setContent(request.content());
    if (request.status() != null) {
      task.setStatus(request.status());
    }
    return TaskResponse.from(taskRepository.save(task));
  }

  public void delete(UUID ownerId, UUID taskId) {
    taskRepository.delete(getOwnedTaskOrThrow(ownerId, taskId));
  }

  private Task getOwnedTaskOrThrow(UUID ownerId, UUID taskId) {
    return taskRepository.findByIdAndOwnerId(taskId, ownerId)
        .orElseThrow(() -> ApiException.notFound("Task " + taskId + " not found"));
  }

  private static void validate(TaskRequest request) {
    if (request == null || request.title() == null || request.title().isBlank()) {
      throw ApiException.badRequest("Title must not be blank");
    }
    if (request.title().trim().length() > MAX_TITLE_LENGTH) {
      throw ApiException.badRequest("Title must be at most " + MAX_TITLE_LENGTH + " characters");
    }
    if (request.content() == null) {
      throw ApiException.badRequest("Content is required");
    }
    if (request.content().length() > MAX_CONTENT_LENGTH) {
      throw ApiException.badRequest("Content must be at most " + MAX_CONTENT_LENGTH + " characters");
    }
  }
}