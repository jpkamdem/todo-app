package com.jpkamdem.todoapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jpkamdem.todoapp.dto.LoginRequest;
import com.jpkamdem.todoapp.dto.RegisterRequest;
import com.jpkamdem.todoapp.dto.TokenResponse;
import com.jpkamdem.todoapp.dto.UpdateProfileRequest;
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
    if (request == null) {
      throw ApiException.badRequest("Request body is required");
    }
    validateName(request.name());
    validateEmail(request.email());
    validatePassword(request.password());

    String email = normalizeEmail(request.email());
    if (appUserRepository.existsByEmail(email)) {
      throw emailAlreadyUsed();
    }

    AppUser user = AppUser.builder()
        .name(request.name().trim())
        .email(email)
        .passwordHash(passwordEncoder.encode(request.password()))
        .build();
    return saveOrThrowConflict(user);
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
    return UserResponse.from(getUserOrThrow(userId));
  }

  @Transactional
  public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
    if (request == null) {
      throw ApiException.badRequest("Request body is required");
    }
    validateName(request.name());
    validateEmail(request.email());

    AppUser user = getUserOrThrow(userId);
    String email = normalizeEmail(request.email());
    if (!email.equals(user.getEmail()) && appUserRepository.existsByEmail(email)) {
      throw emailAlreadyUsed();
    }

    user.setName(request.name().trim());
    user.setEmail(email);
    return saveOrThrowConflict(user);
  }

  /**
   * Deletes the account; its tasks are removed by the database (on delete
   * cascade).
   */
  @Transactional
  public void deleteAccount(UUID userId) {
    appUserRepository.delete(getUserOrThrow(userId));
  }

  private AppUser getUserOrThrow(UUID userId) {
    return appUserRepository.findById(userId)
        .orElseThrow(() -> ApiException.unauthorized("User no longer exists"));
  }

  private UserResponse saveOrThrowConflict(AppUser user) {
    try {
      return UserResponse.from(appUserRepository.saveAndFlush(user));
    } catch (DataIntegrityViolationException exception) {
      throw emailAlreadyUsed(); // concurrent request using the same email
    }
  }

  private static ApiException emailAlreadyUsed() {
    return ApiException.conflict("Email is already registered");
  }

  private static String normalizeEmail(String email) {
    return email.trim().toLowerCase(Locale.ROOT);
  }

  private static void validateName(String name) {
    if (name == null || name.isBlank()) {
      throw ApiException.badRequest("Name must not be blank");
    }
    if (name.trim().length() > MAX_NAME_LENGTH) {
      throw ApiException.badRequest("Name must be at most " + MAX_NAME_LENGTH + " characters");
    }
  }

  private static void validateEmail(String email) {
    if (email == null || email.trim().length() > MAX_EMAIL_LENGTH
        || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
      throw ApiException.badRequest("Email is invalid");
    }
  }

  private static void validatePassword(String password) {
    if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
      throw ApiException.badRequest("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
    }
    if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
      throw ApiException.badRequest("Password is too long");
    }
  }
}