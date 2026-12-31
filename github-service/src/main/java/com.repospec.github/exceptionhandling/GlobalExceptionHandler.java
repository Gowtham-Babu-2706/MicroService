package com.repospec.github.exceptionhandling;

import com.repospec.github.dto.ErrorResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException exception)
    {
        ErrorResponse errorResponse = new ErrorResponse(409, "Resource conflict or duplicate action", LocalDateTime.now().toString());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleBadRequestException(BadRequestException exception)
    {
        ErrorResponse errorResponse = new ErrorResponse(400, exception.getMessage(), LocalDateTime.now().toString());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleUnauthorizedException(UnauthorizedException exception) {
        ErrorResponse errorResponse = new ErrorResponse(401, exception.getMessage(),LocalDateTime.now().toString());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }
    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleForbiddenException(ForbiddenException exception) {
        ErrorResponse errorResponse = new ErrorResponse(403, exception.getMessage(), LocalDateTime.now().toString());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }
    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleConflictException(ConflictException exception) {
        ErrorResponse errorResponse = new ErrorResponse(409, exception.getMessage(), LocalDateTime.now().toString());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }
    @ExceptionHandler
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException exception)
    {
        ErrorResponse errorResponse = new ErrorResponse(404, exception.getMessage(), LocalDateTime.now().toString());
        return  ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

}
