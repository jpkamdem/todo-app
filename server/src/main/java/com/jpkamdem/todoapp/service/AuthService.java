package com.jpkamdem.todoapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jpkamdem.todoapp.dto.LoginRequest;
import com.jpkamdem.todoapp.dto.RegisterRequest;
import com.jpkamdem.todoapp.dto.TokenResponse;
import com.jpkamdem.todoapp.dto.UserResponse;
import com.jpkamdem.todoapp.exception.ApiException;
import com.jpkamdem.todoapp.model.AppUser;
import com.jpkamdem.todoapp.repository.AppUserRepository;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AuthService {

  private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
  private static final int MAX_NAME_LENGTH = 75;
  private static final int MAX_EMAIL_LENGTH = 254;
  private static final int MIN_PASSWORD_LENGTH = 8;
  private static final int MAX_PASSWORD_BYTES = 72; // BCrypt limit

  private final AppUserRepository appUserRepository;
  private final PasswordEncoder passwordEncoder;
  private final TokenService tokenService;

  @Transactional
  public UserResponse register(RegisterRequest request) {
    validate(request);
    String email = normalizeEmail(request.email());

    if (appUserRepository.existsByEmail(email)) {
      throw emailAlreadyUsed();
    }

    AppUser user = AppUser.builder()
        .name(request.name().trim())
        .email(email)
        .passwordHash(passwordEncoder.encode(request.password()))
        .build();
    try {
      return UserResponse.from(appUserRepository.saveAndFlush(user));
    } catch (DataIntegrityViolationException exception) {
      throw emailAlreadyUsed(); // concurrent registration with the same email
    }
  }

  @Transactional(readOnly = true)
  public TokenResponse login(LoginRequest request) {
    if (request == null || request.email() == null || request.password() == null) {
      throw ApiException.badRequest("Email and password are required");
    }

    AppUser user = appUserRepository.findByEmail(normalizeEmail(request.email()))
        .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
        .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));

    return tokenService.issueToken(user);
  }

  @Transactional(readOnly = true)
  public UserResponse getProfile(UUID userId) {
    return appUserRepository.findById(userId)
        .map(UserResponse::from)
        .orElseThrow(() -> ApiException.unauthorized("User no longer exists"));
  }

  private static ApiException emailAlreadyUsed() {
    return ApiException.conflict("Email is already registered");
  }

  private static String normalizeEmail(String email) {
    return email.trim().toLowerCase(Locale.ROOT);
  }

  private static void validate(RegisterRequest request) {
    if (request == null || request.name() == null || request.name().isBlank()) {
      throw ApiException.badRequest("Name must not be blank");
    }
    if (request.name().trim().length() > MAX_NAME_LENGTH) {
      throw ApiException.badRequest("Name must be at most " + MAX_NAME_LENGTH + " characters");
    }
    if (request.email() == null || request.email().trim().length() > MAX_EMAIL_LENGTH
        || !EMAIL_PATTERN.matcher(request.email().trim()).matches()) {
      throw ApiException.badRequest("Email is invalid");
    }
    if (request.password() == null || request.password().length() < MIN_PASSWORD_LENGTH) {
      throw ApiException.badRequest("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
    }
    if (request.password().getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
      throw ApiException.badRequest("Password is too long");
    }
  }
}