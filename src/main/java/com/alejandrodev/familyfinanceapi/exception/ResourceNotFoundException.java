package com.alejandrodev.familyfinanceapi.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a requested resource cannot be found in the system.
 * 
 * This exception is mapped to HTTP status 404 (Not Found) automatically
 * by using the {@link ResponseStatus} annotation.</p>
 * 
 * Typically used in service layers when an entity is requested by ID
 * or unique key but does not exist.</p>
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

   /**
    * Constructs a new ResourceNotFoundException with the specified detail message.
    *
    * @param message the detail message explaining the reason for the exception
    */
   public ResourceNotFoundException(String message) {
      super(message);
   }
}
