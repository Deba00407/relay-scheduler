package com.debanjan.personal_projects.relay_scheduler.services;

import com.debanjan.personal_projects.relay_scheduler.dtos.ApiResponse;
import com.debanjan.personal_projects.relay_scheduler.exceptions.InvalidJobException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionsGlobalHandler {

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse> handleConstraintViolation(ConstraintViolationException ex){

        Map<String, Object> errors = new HashMap<>();

        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String field = violation.getPropertyPath().toString();
            String message = violation.getMessage();
            errors.put(field, message);
        }

        ApiResponse body = ApiResponse.builder()
                .timeStamp(Instant.now())
                .response("Constraint validation failed")
                .arguments(errors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex){
        Map<String, Object> errors = new HashMap<>();

        for(FieldError fieldError : ex.getBindingResult().getFieldErrors()){
            String field = fieldError.getField();
            String message = fieldError.getDefaultMessage();
            errors.put(field, message);
        }

        ApiResponse body = ApiResponse.builder()
                .timeStamp(Instant.now())
                .response("Method arguments validation failed")
                .arguments(errors)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(InvalidJobException.class)
    public ResponseEntity<ApiResponse> handleInvalidJob(InvalidJobException ex) {
        ApiResponse body = ApiResponse.builder()
                .timeStamp(Instant.now())
                .response("Invalid job configuration")
                .arguments(Map.of("error", ex.getMessage()))
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
