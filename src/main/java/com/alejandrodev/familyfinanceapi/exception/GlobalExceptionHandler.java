package com.alejandrodev.familyfinanceapi.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

/**
 * Global exception handler for the application.
 * Handles validation errors, resource not found exceptions, and generic exceptions.
 * Provides structured JSON responses for API clients.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

   /**
    * Status code: 400 Bad Request.
    * Handles validation errors when @Valid fails on request bodies.
    *
    * @param ex the exception thrown during validation
    * @return a ResponseEntity with a map of field names and error messages, HTTP 400 Bad Request
    */
   @ExceptionHandler(MethodArgumentNotValidException.class)
   public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
      Map<String, String> errors = new HashMap<>();
      ex.getBindingResult().getFieldErrors().forEach(error ->
         errors.put(error.getField(), error.getDefaultMessage())
      );
      return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
   }

   /**
    * Status code: 400 Bad Request.
    * Handles bad request exceptions.
    *
    * @param ex the BadRequestException thrown
    * @param request the current web request
    * @return a ResponseEntity containing a structured error message, HTTP 400 Bad Request
    */
   @ExceptionHandler(BadRequestException.class)
   public ResponseEntity<?> handleBadRequest(BadRequestException ex, WebRequest request) {
      return this.buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request);
   }

   /**
    * Status code: 401 Unauthorized.
    * Handles authentication exceptions when user credentials are invalid or token is expired.
    *
    * @param ex the AuthenticationException thrown
    * @param request the current web request
    * @return a ResponseEntity containing a structured error message, HTTP 401 Unauthorized
    */
   @ExceptionHandler(AuthenticationException.class)
   public ResponseEntity<?> handleUnauthorized(AuthenticationException ex, WebRequest request) {
      return this.buildErrorResponse(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", ex.getMessage(), request);
   }

   /**
    * Status code: 404 Not Found.
    * Handles cases when a requested resource is not found.
    *
    * @param ex the ResourceNotFoundException thrown
    * @param request the current web request
    * @return a ResponseEntity containing a structured error message, HTTP 404 Not Found
    */
   @ExceptionHandler(ResourceNotFoundException.class)
   public ResponseEntity<?> handleResourceNotFound(ResourceNotFoundException ex, WebRequest request) {
      return this.buildErrorResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request);
   }

   /**
    * Status code: 403 Forbidden.
    * Handles cases where access to a resource is explicitly forbidden
    * due to insufficient permissions or business rules.
    *
    * This method captures {@link ResourceForbiddenException} thrown
    * by controllers or service layers and returns a structured JSON
    * response containing details about the access denial.
    *
    * @param ex      the {@link ResourceForbiddenException} that was thrown
    * @param request the current {@link WebRequest}, used to extract request path and context
    * @return a {@link ResponseEntity} containing a structured error response with HTTP 403 Forbidden status
   */
   @ExceptionHandler(ResourceForbiddenException.class)
   public ResponseEntity<?> handleResourceForbbiden(ResourceNotFoundException ex, WebRequest request) {
      return this.buildErrorResponse(HttpStatus.FORBIDDEN, "Access Denied", ex.getMessage(), request);
   }

   /**
    * Status code: 403 Forbidden.
    * Handles authorization denied exceptions.
    *
    * @param ex the AuthorizationDeniedException thrown
    * @param request the current web request
    * @return a ResponseEntity containing a structured error message, HTTP 403 Forbidden
    */
   @ExceptionHandler(AuthorizationDeniedException.class)
   public ResponseEntity<Map<String, Object>> handleAuthorizationDenied(AuthorizationDeniedException ex, WebRequest request) {
      return this.buildErrorResponse(HttpStatus.FORBIDDEN, "Access Denied", ex.getMessage(), request);
   }

   /**
    * Status code: 409 Conflict.
    * Handles duplicate key violations such as unique constraint errors
    * (e.g., duplicate username or email).
    */
   @ExceptionHandler(DataIntegrityViolationException.class)
   public ResponseEntity<?> handleDataIntegrityViolation(DataIntegrityViolationException ex, WebRequest request) {
      return this.buildErrorResponse(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request);
   }

   /**
    * Status code: 410 Gone.
    * Handles cases where a resource is no longer available.
    *
    * @param ex the ResourceGoneException thrown
    * @param request the current web request
    * @return a ResponseEntity containing a structured error message, HTTP 410 Gone
    */
   @ExceptionHandler(ResourceGoneException.class)
   public ResponseEntity<?> handleResourceGone(ResourceGoneException ex, WebRequest request) {
      return this.buildErrorResponse(HttpStatus.GONE, "Gone",  ex.getMessage(), request);
   }

   /**
    * Status code: 500 Internal Server Error.
    * Handles all uncaught exceptions in the application.
    *
    * @param ex the exception thrown
    * @param request the current web request
    * @return a ResponseEntity containing a structured error message, HTTP 500 Internal Server Error
    */
   @ExceptionHandler(Exception.class)
   public ResponseEntity<?> handleGenericException(Exception ex, WebRequest request) {
      return this.buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", ex.getMessage(), request);
   }

   /**
    * Builds a standardized error response for all exception handlers.
    *
    * @param status  the HTTP status to return
    * @param error   a short error description (e.g., "Not Found", "Access Denied")
    * @param message a detailed error message
    * @param request the current web request
    * @return a ResponseEntity containing a consistent JSON error structure
    */
   private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String error, String message, WebRequest request) {

      Map<String, Object> body = Map.of(
            "timestamp", LocalDateTime.now(),
            "status", status.value(),
            "error", error,
            "message", message,
            "path", request.getDescription(false).replace("uri=", "")
      );

      return new ResponseEntity<>(body, status);
   }
}
