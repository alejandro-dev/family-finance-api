package com.alejandrodev.familyfinanceapi.exception;

/**
 * Exception thrown when a requested resource is no longer available.
 * 
 * This exception is mapped to HTTP status 410 (Gone) automatically
 * by using the {@link ResponseStatus} annotation.
 * 
 * Typically used in service or controller layers when a resource is no longer
 * available for use, e.g. because it has been deleted or is no longer accessible.
 */
public class ResourceGoneException extends RuntimeException {

   /**
    * Constructs a new ResourceGoneException with the specified detail message.
    *
    * @param message the detail message explaining the reason for the exception    
    */
   public ResourceGoneException(String message) {
      super(message);
   }
}
