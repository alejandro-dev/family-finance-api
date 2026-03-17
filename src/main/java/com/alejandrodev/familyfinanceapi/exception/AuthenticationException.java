package com.alejandrodev.familyfinanceapi.exception;

/**
 * Exception thrown when an authentication error occurs.
 * 
 * This exception is mapped to HTTP status 401 (Unauthorized) automatically
 * using the {@link org.springframework.web.bind.annotation.ResponseStatus} annotation.
 * 
 * Typically used in service or controller layers when authentication fails
 * for any reason, e.g. invalid credentials, expired token, etc.
 */
public class AuthenticationException extends RuntimeException {
   /**
    * Constructs a new {@code AuthenticationException} with the specified detail message.
    *
    * @param message the detail message explaining the reason for the bad request
    */
   public AuthenticationException(String message) {
      super(message);
   }
}
