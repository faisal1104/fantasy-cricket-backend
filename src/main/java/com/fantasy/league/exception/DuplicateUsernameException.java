package com.fantasy.league.exception;

public class DuplicateUsernameException extends RuntimeException {

  public DuplicateUsernameException(String username) {
    super("Username already taken: " + username);
  }
}
