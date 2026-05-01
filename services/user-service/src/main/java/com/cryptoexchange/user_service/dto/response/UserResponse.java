package com.cryptoexchange.user_service.dto.response;

import com.cryptoexchange.user_service.entity.UserRole;
import com.cryptoexchange.user_service.entity.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private UserStatus status;
    private UserRole role;
    private boolean emailVerified;
    private LocalDateTime createdAt;
}