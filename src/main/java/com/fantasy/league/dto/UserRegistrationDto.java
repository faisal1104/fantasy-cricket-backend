package com.fantasy.league.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegistrationDto {
  @NotBlank private String username;

  @NotBlank private String password;
}
