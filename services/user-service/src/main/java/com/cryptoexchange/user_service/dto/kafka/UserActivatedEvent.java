package com.cryptoexchange.user_service.dto.kafka;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UserActivatedEvent {

    private UUID userId;
    private String email;
    private LocalDateTime activatedAt;
}
