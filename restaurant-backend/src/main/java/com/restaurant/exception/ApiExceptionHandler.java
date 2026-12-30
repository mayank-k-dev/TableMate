package com.restaurant.exception;

import jakarta.persistence.EntityNotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

  @ExceptionHandler(EntityNotFoundException.class)
  ResponseEntity<Map<String, Object>> notFound(Exception e) {
    return response(HttpStatus.NOT_FOUND, e.getMessage());
  }

  @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
  ResponseEntity<Map<String, Object>> bad(Exception e) {
    String m = e.getMessage();
    if (e instanceof MethodArgumentNotValidException x && x.getBindingResult().getFieldError() != null) {
      m = x.getBindingResult().getFieldError().getDefaultMessage();
    }
    return response(HttpStatus.BAD_REQUEST, m);
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  ResponseEntity<Map<String, Object>> conflict(Exception e) {
    return response(
        HttpStatus.CONFLICT,
        "Cannot delete or save this record because of a duplicate value or an existing relationship."
    );
  }

  @ExceptionHandler(IllegalStateException.class)
  ResponseEntity<Map<String, Object>> rule(Exception e) {
    return response(HttpStatus.CONFLICT, e.getMessage());
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<Map<String, Object>> unexpected(Exception e) {
    log.error("Unhandled exception in REST API", e);
    return response(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected server error occurred.");
  }

  private ResponseEntity<Map<String, Object>> response(HttpStatus s, String message) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("status", s.value());
    body.put("error", s.getReasonPhrase());
    body.put("message", message);
    return ResponseEntity.status(s).body(body);
  }
}
