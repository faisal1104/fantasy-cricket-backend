package com.fantasy.league.dto;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;

@Getter
@Setter
public class UserRegistrationDto {
    @NotBlank
    private String username;

    @NotBlank
    private String password;
}

