package com.fantasy.league.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private ResponseEntity<AppError> buildResponseEntity(AppError appError) {
    return ResponseEntity.status(appError.getCode()).body(appError);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<AppError> handleValidationErrors(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    List<String> errors =
        ex.getBindingResult().getFieldErrors().stream()
            .map(GlobalExceptionHandler::formatFieldError)
            .collect(Collectors.toList());

    String message = String.join("; ", errors);
    return buildResponseEntity(
        new AppError(HttpStatus.BAD_REQUEST.value(), path(request), message));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<AppError> handleIllegalArgument(
      IllegalArgumentException ex, HttpServletRequest request) {
    return buildResponseEntity(
        new AppError(HttpStatus.BAD_REQUEST.value(), path(request), ex.getMessage()));
  }

  @ExceptionHandler(DuplicateUsernameException.class)
  public ResponseEntity<AppError> handleDuplicateUsername(
      DuplicateUsernameException ex, HttpServletRequest request) {
    return buildResponseEntity(
        new AppError(HttpStatus.CONFLICT.value(), path(request), ex.getMessage()));
  }

  @ExceptionHandler(InvalidCredentialsException.class)
  public ResponseEntity<AppError> handleInvalidCredentials(
      InvalidCredentialsException ex, HttpServletRequest request) {
    return buildResponseEntity(
        new AppError(HttpStatus.UNAUTHORIZED.value(), path(request), ex.getMessage()));
  }

  @ExceptionHandler(PlayerNotFoundException.class)
  public ResponseEntity<AppError> handlePlayerNotFound(
      PlayerNotFoundException ex, HttpServletRequest request) {
    return buildResponseEntity(
        new AppError(HttpStatus.NOT_FOUND.value(), path(request), ex.getMessage()));
  }

  @ExceptionHandler(SquadInvalidException.class)
  public ResponseEntity<AppError> handleSquadInvalid(
      SquadInvalidException ex, HttpServletRequest request) {
    return buildResponseEntity(
        new AppError(HttpStatus.BAD_REQUEST.value(), path(request), ex.getMessage()));
  }

  @ExceptionHandler(SquadNotFoundException.class)
  public ResponseEntity<AppError> handleSquadNotFound(
      SquadNotFoundException ex, HttpServletRequest request) {
    return buildResponseEntity(
        new AppError(HttpStatus.NOT_FOUND.value(), path(request), ex.getMessage()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<AppError> handleUnexpected(Exception ex, HttpServletRequest request) {
    return buildResponseEntity(
        new AppError(HttpStatus.INTERNAL_SERVER_ERROR.value(), path(request), "Unexpected error"));
  }

  private static String formatFieldError(FieldError error) {
    if (error.getField() == null) {
      return error.getDefaultMessage();
    }
    return error.getField() + ": " + error.getDefaultMessage();
  }

  private static String path(HttpServletRequest req) {
    return req != null ? req.getRequestURI() : "N/A";
  }
}
