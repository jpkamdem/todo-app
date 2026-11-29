package com.jpkamdem.todoapp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.jpkamdem.todoapp.dto.LoginRequest;
import com.jpkamdem.todoapp.dto.RegisterRequest;
import com.jpkamdem.todoapp.dto.TokenResponse;
import com.jpkamdem.todoapp.dto.UpdateProfileRequest;
import com.jpkamdem.todoapp.dto.UserResponse;
import com.jpkamdem.todoapp.service.AuthService;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public UserResponse register(@RequestBody RegisterRequest request) {
    return authService.register(request);
  }

  @PostMapping("/login")
  public TokenResponse login(@RequestBody LoginRequest request) {
    return authService.login(request);
  }

  @GetMapping("/me")
  public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
    return authService.getProfile(currentUserId(jwt));
  }

  @PutMapping("/me")
  public UserResponse updateProfile(
      @AuthenticationPrincipal Jwt jwt,
      @RequestBody UpdateProfileRequest request) {
    return authService.updateProfile(currentUserId(jwt), request);
  }

  @DeleteMapping("/me")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteAccount(@AuthenticationPrincipal Jwt jwt) {
    authService.deleteAccount(currentUserId(jwt));
  }

  private static UUID currentUserId(Jwt jwt) {
    return UUID.fromString(jwt.getSubject());
  }
}