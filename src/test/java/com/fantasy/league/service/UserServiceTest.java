package com.fantasy.league.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fantasy.league.dto.LoginDto;
import com.fantasy.league.dto.UserRegistrationDto;
import com.fantasy.league.exception.DuplicateUsernameException;
import com.fantasy.league.exception.InvalidCredentialsException;
import com.fantasy.league.model.User;
import com.fantasy.league.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock private UserRepository userRepository;

  @Mock private PasswordEncoder passwordEncoder;

  @Test
  void register_shouldThrowDuplicateUsername_whenUsernameExists() {
    when(userRepository.existsByUsernameIgnoreCase(eq("virat"))).thenReturn(true);

    UserService userService = new UserService(userRepository, passwordEncoder);
    UserRegistrationDto dto = new UserRegistrationDto();
    dto.setUsername("Virat");
    dto.setPassword("secret");

    assertThatThrownBy(() -> userService.register(dto))
        .isInstanceOf(DuplicateUsernameException.class)
        .hasMessageContaining("Username already taken");
  }

  @Test
  void register_shouldThrowIllegalArgument_whenPasswordIsEmpty() {
    UserService userService = new UserService(userRepository, passwordEncoder);
    UserRegistrationDto dto = new UserRegistrationDto();
    dto.setUsername("Virat");
    dto.setPassword("");

    assertThatThrownBy(() -> userService.register(dto))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Password must not be empty");
  }

  @Test
  void register_shouldEncodePasswordAndSaveUser_whenValid() {
    when(userRepository.existsByUsernameIgnoreCase(eq("virat"))).thenReturn(false);
    when(passwordEncoder.encode(eq("secret"))).thenReturn("encoded");

    User saved = new User("virat", "encoded");
    saved.setId(1L);
    when(userRepository.save(any(User.class))).thenReturn(saved);

    UserService userService = new UserService(userRepository, passwordEncoder);
    UserRegistrationDto dto = new UserRegistrationDto();
    dto.setUsername("Virat");
    dto.setPassword("secret");

    User result = userService.register(dto);

    assertThat(result.getId()).isEqualTo(1L);
    assertThat(result.getUsername()).isEqualTo("virat");
    assertThat(result.getPassword()).isEqualTo("encoded");
    verify(userRepository).save(any(User.class));
  }

  @Test
  void authenticate_shouldReturnUser_whenPasswordMatches() {
    User stored = new User("virat", "encoded");

    when(userRepository.findByUsernameIgnoreCase(eq("virat")))
        .thenReturn(java.util.Optional.of(stored));
    when(passwordEncoder.matches(eq("secret"), eq("encoded"))).thenReturn(true);

    UserService userService = new UserService(userRepository, passwordEncoder);
    LoginDto dto = new LoginDto("Virat", "secret");

    User result = userService.authenticate(dto);

    assertThat(result.getUsername()).isEqualTo("virat");
  }

  @Test
  void authenticate_shouldThrowInvalidCredentials_whenPasswordDoesNotMatch() {
    User stored = new User("virat", "encoded");

    when(userRepository.findByUsernameIgnoreCase(eq("virat")))
        .thenReturn(java.util.Optional.of(stored));
    when(passwordEncoder.matches(eq("wrong"), eq("encoded"))).thenReturn(false);

    UserService userService = new UserService(userRepository, passwordEncoder);
    LoginDto dto = new LoginDto("Virat", "wrong");

    assertThatThrownBy(() -> userService.authenticate(dto))
        .isInstanceOf(InvalidCredentialsException.class);
  }
}
