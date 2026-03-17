package com.alejandrodev.familyfinanceapi.exception;

/**
 * Exception thrown when a bad request is made to the server.
 * 
 * This exception is mapped to HTTP status 400 (Bad Request) automatically
 * using the {@link org.springframework.web.bind.annotation.ResponseStatus} annotation.
 * 
 * Typically used in service or controller layers when the client sends
 * invalid data or parameters that prevent the server from processing the request.
 */
public class BadRequestException extends RuntimeException {
   /**
    * Constructs a new {@code BadRequestException} with the specified detail message.
    *
    * @param message the detail message explaining the reason for the bad request
    */
   public BadRequestException(String message) {
      super(message);
   }
}
