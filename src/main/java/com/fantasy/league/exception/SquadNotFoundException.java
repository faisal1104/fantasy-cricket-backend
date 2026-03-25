package com.fantasy.league.exception;

public class SquadNotFoundException extends RuntimeException {
  public SquadNotFoundException(Long userId) {
    super("Squad not found for userId=" + userId);
  }
}
