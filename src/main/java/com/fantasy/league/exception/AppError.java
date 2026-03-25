package com.fantasy.league.exception;

import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class AppError {
  private final OffsetDateTime timestamp = OffsetDateTime.now();
  private final int code;
  private final String path;
  private final String message;
}
