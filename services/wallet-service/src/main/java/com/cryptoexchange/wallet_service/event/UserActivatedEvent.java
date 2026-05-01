package com.cryptoexchange.wallet_service.event;

import com.fasterxml.jackson.annotation.JsonFormat;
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
public class UserActivatedEvent {
    private UUID userId;
    private String email;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private LocalDateTime activatedAt;
}