package com.cryptoexchange.user_service.service;

import com.cryptoexchange.user_service.dto.kafka.UserActivatedEvent;
import com.cryptoexchange.user_service.dto.kafka.UserRegisteredEvent;
import com.cryptoexchange.user_service.dto.request.LoginRequest;
import com.cryptoexchange.user_service.dto.request.RegisterRequest;
import com.cryptoexchange.user_service.dto.response.AuthResponse;
import com.cryptoexchange.user_service.dto.response.UserResponse;
import com.cryptoexchange.user_service.entity.*;
import com.cryptoexchange.user_service.exception.InvalidCredentialsException;
import com.cryptoexchange.user_service.exception.InvalidTokenException;
import com.cryptoexchange.user_service.exception.UserAlreadyExistsException;
import com.cryptoexchange.user_service.mapper.UserMapper;
import com.cryptoexchange.user_service.repository.UserRepository;
import com.cryptoexchange.user_service.repository.VerificationTokenRepository;
import com.cryptoexchange.user_service.security.UserPrincipal;
import com.cryptoexchange.user_service.util.CookieUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final CookieUtils cookieUtils;
    private final AuthenticationManager authenticationManager;
    private final VerificationTokenRepository verificationTokenRepository;
    private final UserEventPublisher userEventPublisher;
    private final RedisTemplate<String, Object> redisTemplate;


    @Value("${app.auto-verify-email:false}")
    private boolean autoVerifyEmail;

    @Value("${app.verification-token-expiry-hours:24}")
    private int verificationTokenExpiryHours;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        log.info("=== REGISTER REQUEST RECEIVED ===");
        log.info("email={}, firstName={}, lastName={}, password_isnull={}",
                request.getEmail(),
                request.getFirstName(),
                request.getLastName(),
                request.getPassword() == null);

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException(
                    "User with email " + request.getEmail() + " already exists"
            );
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .status(UserStatus.PENDING_VERIFICATION)
                .role(UserRole.USER)
                .emailVerified(false)
                .build();

        User savedUser = userRepository.save(user);


        String tokenValue = UUID.randomUUID().toString();
        VerificationToken verificationToken = VerificationToken.builder()
                .user(savedUser)
                .token(tokenValue)
                .tokenType(TokenType.EMAIL_VERIFICATION)
                .expiresAt(LocalDateTime.now().plusHours(verificationTokenExpiryHours))
                .build();
        verificationTokenRepository.save(verificationToken);
        log.info("Verification token created for user: {}", savedUser.getId());

        UserRegisteredEvent event = UserRegisteredEvent.builder()
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .firstName(savedUser.getFirstName())
                .verificationToken(tokenValue)
                .occurredAt(LocalDateTime.now())
                .build();
        userEventPublisher.publishUserRegistered(event);

        return userMapper.toResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        log.info("Login attempt for email: {}", request.getEmail());

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (DisabledException e) {
            throw new InvalidCredentialsException("Please verify your email before logging in");
        } catch (LockedException e) {
            throw new InvalidCredentialsException("Account is locked or banned");
        } catch (BadCredentialsException e) {
            log.warn("Failed login attempt for email: {}", request.getEmail());
            throw new InvalidCredentialsException("Invalid email or password");
        }

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        System.out.println(userPrincipal);
        User user = userPrincipal.getUser();

        String accessToken = jwtService.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name()
        );

        String refreshToken = jwtService.generateRefreshToken(
                user.getId(), user.getEmail()
        );

        redisTemplate.opsForValue().set(
                "refresh:" + user.getId(),
                refreshToken,
                Duration.ofDays(7)
        );

        cookieUtils.addRefreshTokenCookie(
                response, refreshToken, jwtService.getRefreshTokenExpirationSeconds()
        );

        log.info("User logged in successfully: {}", user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .user(userMapper.toResponse(user))
                .build();
    }

    public AuthResponse refreshAccessToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidCredentialsException("Refresh token is missing");
        }

        if (!jwtService.isTokenValid(refreshToken)) {
            throw new InvalidCredentialsException("Refresh token is expired or invalid");
        }

        String email = jwtService.extractEmail(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new InvalidCredentialsException("Account is not active");
        }

        String stored = (String) redisTemplate.opsForValue().get("refresh:" + user.getId());
        if (stored == null || !stored.equals(refreshToken)) {
            throw new InvalidCredentialsException("Token revoked");
        }

        String newAccessToken = jwtService.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name()
        );

        log.info("Access token refreshed for user: {}", user.getId());

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .user(userMapper.toResponse(user))
                .build();
    }

    public void logout(HttpServletResponse response, UUID userId) {
        redisTemplate.delete("refresh:" + userId);
        cookieUtils.deleteRefreshTokenCookie(response);
        log.info("User logged out");
    }


    @Transactional
    public void verifyEmail(String token) {
        log.info("Email verification attempt with token: {}", token);

        if (token == null || token.isBlank()) {
            throw new InvalidTokenException("Token is required");
        }

        VerificationToken verificationToken = verificationTokenRepository.findByToken(token)
                .orElseThrow(() -> new InvalidTokenException("Invalid or unknown token"));

        if (verificationToken.getTokenType() != TokenType.EMAIL_VERIFICATION) {
            throw new InvalidTokenException("Token type mismatch");
        }

        if (verificationToken.isUsed()) {
            throw new InvalidTokenException("Token has already been used");
        }

        if (verificationToken.isExpired()) {
            throw new InvalidTokenException("Token has expired");
        }

        User user = verificationToken.getUser();
        user.setStatus(UserStatus.ACTIVE);
        user.setEmailVerified(true);
        userRepository.save(user);

        UserActivatedEvent event = UserActivatedEvent.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .activatedAt(LocalDateTime.now())
                .build();

        userEventPublisher.publishUserActivated(event);

        verificationToken.setUsedAt(LocalDateTime.now());
        verificationTokenRepository.save(verificationToken);

        log.info("Email verified successfully for user: {}", user.getId());
    }
}