package com.alejandrodev.familyfinanceapi.security.handlers;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Custom handler for Spring Security's AccessDeniedException.
 *
 * This handler intercepts all forbidden access attempts (HTTP 403)
 * when an authenticated user tries to access a resource without sufficient permissions.
 * It returns a JSON response with a standardized error format.
*/
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

   private final ObjectMapper mapper = new ObjectMapper();

   /**
     * Handles AccessDeniedException thrown by Spring Security.
     *
     * This method is invoked whenever a user is authenticated but does not have
     * the required roles or authorities to access a given resource.
     *
     * @param request the current HTTP request
     * @param response the HTTP response
     * @param accessDeniedException the exception thrown by Spring Security
     * @throws IOException if an input or output error occurs
     * @throws ServletException if a servlet-specific error occurs
   */
   @Override
   public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException) throws IOException, ServletException {
      // Configuramos el código de estado HTTP 403 (Forbidden)
      response.setStatus(HttpStatus.FORBIDDEN.value());

      // Indicamos que la respuesta será en formato JSON
      response.setContentType("application/json");

      // Construimos el cuerpo de la respuesta con información detallada del error
      Map<String, Object> body = Map.of(
               "timestamp", LocalDateTime.now(),
               "status", HttpStatus.FORBIDDEN.value(),
               "error", "Access Denied",
               "message", accessDeniedException.getMessage(),
               "path", request.getRequestURI()
      );

      // Escribimos el JSON en la respuesta
      mapper.writeValue(response.getWriter(), body);
   }
}
