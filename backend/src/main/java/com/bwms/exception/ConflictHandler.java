package com.bwms.exception;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class ConflictHandler {
  @ExceptionHandler(DataIntegrityViolationException.class)
  ResponseEntity<Map<String, Object>> conflict(DataIntegrityViolationException e) {
    return ResponseEntity.status(409).body(Map.of("status", 409, "message", "Duplicate value, or this record is used by other records"));
  }
}
