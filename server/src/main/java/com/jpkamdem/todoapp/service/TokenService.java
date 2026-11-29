package com.jpkamdem.todoapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.jpkamdem.todoapp.config.JwtProperties;
import com.jpkamdem.todoapp.dto.TokenResponse;
import com.jpkamdem.todoapp.model.AppUser;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TokenService {

  private static final String ISSUER = "todo-api";
  private static final String TOKEN_TYPE = "Bearer";

  private final JwtEncoder jwtEncoder;
  private final JwtProperties jwtProperties;

  public TokenResponse issueToken(AppUser user) {
    Instant issuedAt = Instant.now();
    Instant expiresAt = issuedAt.plus(jwtProperties.expiration());

    JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer(ISSUER)
        .issuedAt(issuedAt)
        .expiresAt(expiresAt)
        .subject(user.getId().toString())
        .claim("email", user.getEmail())
        .build();
    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

    String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    return new TokenResponse(token, TOKEN_TYPE, jwtProperties.expiration().toSeconds());
  }
}