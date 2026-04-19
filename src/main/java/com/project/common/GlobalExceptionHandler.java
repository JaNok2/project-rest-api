package com.project.common;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> beanValidation(MethodArgumentNotValidException ex){
        Map<String,Object> details = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> details.put(e.getField(), e.getDefaultMessage()));
        return err("validation failed", HttpStatus.BAD_REQUEST, details);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> dup(DataIntegrityViolationException ex){
        return err("conflict (duplicate)", HttpStatus.CONFLICT, Map.of("hint","unique constraint"));
    }
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiError> runtime(RuntimeException ex){
        return err(ex.getMessage(), HttpStatus.BAD_REQUEST, null);
    }
    private ResponseEntity<ApiError> err(String msg, HttpStatus st, Map<String,Object> det){
        return ResponseEntity.status(st).body(new ApiError(msg, st.value(), Instant.now(), det));
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ApiError> forbidden(Exception ex) {
        return err("forbidden", HttpStatus.FORBIDDEN, null);
    }

    @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
    public ResponseEntity<ApiError> unauthorized(Exception ex) {
        return err("unauthorized", HttpStatus.UNAUTHORIZED, null);
    }
}
