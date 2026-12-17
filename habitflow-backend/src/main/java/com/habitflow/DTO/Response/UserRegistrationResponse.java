package com.habitflow.DTO.Response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class UserRegistrationResponse {
    private Long id;

    private String name;

    private String email;

    private String timezone;

    private LocalDateTime createdAt;
}
