package com.bwms.exception;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
  public static class ResourceNotFoundException extends RuntimeException { public ResourceNotFoundException(String m) { super(m); } }
  public static class BusinessRuleException extends RuntimeException { public BusinessRuleException(String m) { super(m); } }
  private ResponseEntity<Map<String, Object>> body(HttpStatus s, String m) {
    return ResponseEntity.status(s).body(Map.of("timestamp", Instant.now().toString(), "status", s.value(), "message", m));
  }
  @ExceptionHandler(BadCredentialsException.class) ResponseEntity<?> bad(Exception e) { return body(HttpStatus.UNAUTHORIZED, "Invalid username or password"); }
  @ExceptionHandler(DisabledException.class) ResponseEntity<?> dis(Exception e) { return body(HttpStatus.UNAUTHORIZED, "Account is disabled"); }
  @ExceptionHandler(AccessDeniedException.class) ResponseEntity<?> den(Exception e) { return body(HttpStatus.FORBIDDEN, "Access denied"); }
  @ExceptionHandler(ResourceNotFoundException.class) ResponseEntity<?> nf(Exception e) { return body(HttpStatus.NOT_FOUND, e.getMessage()); }
  @ExceptionHandler(BusinessRuleException.class) ResponseEntity<?> br(Exception e) { return body(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage()); }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<?> val(MethodArgumentNotValidException e) {
    String m = e.getBindingResult().getFieldErrors().stream().map(f -> f.getField() + " " + f.getDefaultMessage()).reduce((a, b) -> a + "; " + b).orElse("Validation failed");
    return body(HttpStatus.BAD_REQUEST, m);
  }
}
