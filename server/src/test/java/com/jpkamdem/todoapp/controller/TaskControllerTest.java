package com.jpkamdem.todoapp.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.jpkamdem.todoapp.config.SecurityConfig;
import com.jpkamdem.todoapp.dto.TaskRequest;
import com.jpkamdem.todoapp.dto.TaskResponse;
import com.jpkamdem.todoapp.exception.ApiException;
import com.jpkamdem.todoapp.model.TaskStatus;
import com.jpkamdem.todoapp.service.TaskService;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TaskController.class, properties = {
    "app.jwt.secret",
    "app.jwt.expiration",
    "app.cors.allowed-origins"
})
@Import(SecurityConfig.class)
class TaskControllerTest {

  private static final UUID USER_ID = UUID.randomUUID();
  private static final UUID TASK_ID = UUID.randomUUID();

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private TaskService taskService;

  private static TaskResponse sampleTask() {
    return new TaskResponse(TASK_ID, "Buy milk", "2 litres", TaskStatus.not_completed,
        Instant.now(), Instant.now());
  }

  private static org.springframework.test.web.servlet.request.RequestPostProcessor authenticatedUser() {
    return jwt().jwt(token -> token.subject(USER_ID.toString()));
  }

  @Test
  void rejectsRequestsWithoutToken() throws Exception {
    mockMvc.perform(get("/api/tasks"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void listsTasksOfAuthenticatedUser() throws Exception {
    given(taskService.findAll(USER_ID, null)).willReturn(List.of(sampleTask()));

    mockMvc.perform(get("/api/tasks").with(authenticatedUser()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("Buy milk"))
        .andExpect(jsonPath("$[0].status").value("not_completed"));
  }

  @Test
  void returns404WhenTaskMissing() throws Exception {
    given(taskService.findById(USER_ID, TASK_ID)).willThrow(ApiException.notFound("Task not found"));

    mockMvc.perform(get("/api/tasks/" + TASK_ID).with(authenticatedUser()))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.detail").value("Task not found"));
  }

  @Test
  void createsTask() throws Exception {
    given(taskService.create(eq(USER_ID), any(TaskRequest.class))).willReturn(sampleTask());

    mockMvc.perform(post("/api/tasks")
        .with(authenticatedUser())
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"title\":\"Buy milk\",\"content\":\"2 litres\"}"))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.id").value(TASK_ID.toString()));
  }

  @Test
  void deletesTask() throws Exception {
    mockMvc.perform(delete("/api/tasks/" + TASK_ID).with(authenticatedUser()))
        .andExpect(status().isNoContent());
  }
}