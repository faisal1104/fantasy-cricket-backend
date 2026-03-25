package com.fantasy.league.service;

import com.fantasy.league.dto.LoginDto;
import com.fantasy.league.dto.UserRegistrationDto;
import com.fantasy.league.exception.DuplicateUsernameException;
import com.fantasy.league.exception.InvalidCredentialsException;
import com.fantasy.league.model.User;
import com.fantasy.league.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public User register(UserRegistrationDto dto) {
    String username = normalizeUsername(dto.getUsername());
    String password = dto.getPassword();

    if (password == null || password.isBlank()) {
      throw new IllegalArgumentException("Password must not be empty");
    }

    if (userRepository.existsByUsernameIgnoreCase(username)) {
      throw new DuplicateUsernameException(username);
    }

    User user = new User(username, passwordEncoder.encode(password));
    return userRepository.save(user);
  }

  @Transactional(readOnly = true)
  public User authenticate(LoginDto dto) {
    String username = normalizeUsername(dto.getUsername());
    User user =
        userRepository
            .findByUsernameIgnoreCase(username)
            .orElseThrow(InvalidCredentialsException::new);

    if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
      throw new InvalidCredentialsException();
    }

    return user;
  }

  private static String normalizeUsername(String username) {
    if (username == null || username.isBlank()) {
      throw new IllegalArgumentException("Username must not be empty");
    }
    return username.trim().toLowerCase();
  }
}
