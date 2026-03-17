package com.alejandrodev.familyfinanceapi.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when access to a requested resource is explicitly forbidden.
 * 
 * This exception is mapped to HTTP status 403 (Forbidden) automatically
 * using the {@link ResponseStatus} annotation.
 * 
 * Typically used in service or controller layers when a user attempts
 * to access a resource for which they do not have sufficient permissions,
 * or when business rules prevent access.
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class ResourceForbiddenException extends RuntimeException {

    /**
     * Constructs a new {@code ResourceForbiddenException} with the specified detail message.
     *
     * @param message the detail message explaining why access to the resource is forbidden
     */
    public ResourceForbiddenException(String message) {
        super(message);
    }
}