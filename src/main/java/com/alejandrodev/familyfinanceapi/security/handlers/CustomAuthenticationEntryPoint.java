package com.alejandrodev.familyfinanceapi.security.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Custom handler for Spring Security's AuthenticationException.
 *
 * This handler intercepts all unauthorized access attempts (HTTP 401)
 * when a request is made without authentication or with an invalid/expired token.
 * It returns a JSON response with a standardized error format.
 */
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

   private final ObjectMapper mapper = new ObjectMapper();

   /**
    * Handles AuthenticationException thrown by Spring Security.
    *
    * This method is invoked whenever a user tries to access a protected resource
    * without being authenticated or with invalid credentials.
    *
    * @param request the current HTTP request
    * @param response the HTTP response
    * @param authException the exception thrown by Spring Security
    * @throws IOException if an input or output error occurs
    * @throws ServletException if a servlet-specific error occurs
    */
   @Override
   public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
      // Permite manejar LocalDate/LocalDateTime en JSON y evitar timestamps con ObjectMapper
      mapper.registerModule(new JavaTimeModule());
      mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

      // Configuramos el código de estado HTTP 401 (Unauthorized)
      response.setStatus(HttpStatus.UNAUTHORIZED.value());

      // Indicamos que la respuesta será en formato JSON
      response.setContentType("application/json");

      // Construimos el cuerpo de la respuesta con información detallada del error
      Map<String, Object> body = Map.of(
               "timestamp", LocalDateTime.now(),
               "status", HttpStatus.UNAUTHORIZED.value(),
               "error", "Access Denied",
               "message", authException.getMessage(),
               "path", request.getRequestURI()
      );

      // Escribimos el JSON en la respuesta
      mapper.writeValue(response.getWriter(), body);
   }
}
