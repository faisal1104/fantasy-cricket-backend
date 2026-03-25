package com.fantasy.league.controller;

import com.fantasy.league.dto.ApiResponse;
import com.fantasy.league.dto.LoginDto;
import com.fantasy.league.dto.UserRegistrationDto;
import com.fantasy.league.model.User;
import com.fantasy.league.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @PostMapping("/register")
  public ResponseEntity<ApiResponse<Long>> register(@Valid @RequestBody UserRegistrationDto dto) {
    User user = userService.register(dto);
    return ResponseEntity.ok(new ApiResponse<>(user.getId()));
  }

  @PostMapping("/login")
  public ResponseEntity<ApiResponse<Long>> login(@Valid @RequestBody LoginDto dto) {
    User user = userService.authenticate(dto);
    return ResponseEntity.ok(new ApiResponse<>(user.getId()));
  }
}
