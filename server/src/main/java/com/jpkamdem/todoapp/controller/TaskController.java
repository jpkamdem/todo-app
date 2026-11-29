package com.jpkamdem.todoapp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.jpkamdem.todoapp.dto.TaskRequest;
import com.jpkamdem.todoapp.dto.TaskResponse;
import com.jpkamdem.todoapp.model.TaskStatus;
import com.jpkamdem.todoapp.service.TaskService;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

  private final TaskService taskService;

  @GetMapping
  public List<TaskResponse> findAll(
      @AuthenticationPrincipal Jwt jwt,
      @RequestParam(required = false) TaskStatus status) {
    return taskService.findAll(currentUserId(jwt), status);
  }

  @GetMapping("/{id}")
  public TaskResponse findById(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
    return taskService.findById(currentUserId(jwt), id);
  }

  @PostMapping
  public ResponseEntity<TaskResponse> create(
      @AuthenticationPrincipal Jwt jwt,
      @RequestBody TaskRequest request) {
    TaskResponse created = taskService.create(currentUserId(jwt), request);
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(created.id())
        .toUri();
    return ResponseEntity.created(location).body(created);
  }

  @PutMapping("/{id}")
  public TaskResponse update(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID id,
      @RequestBody TaskRequest request) {
    return taskService.update(currentUserId(jwt), id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
    taskService.delete(currentUserId(jwt), id);
  }

  private static UUID currentUserId(Jwt jwt) {
    return UUID.fromString(jwt.getSubject());
  }
}