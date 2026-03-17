package com.alejandrodev.familyfinanceapi.security.filters;

import static com.alejandrodev.familyfinanceapi.security.jwt.JWTConstants.CONTENT_TYPE;
import static com.alejandrodev.familyfinanceapi.security.jwt.JWTConstants.HEADER_AUTHORIZATION;
import static com.alejandrodev.familyfinanceapi.security.jwt.JWTConstants.PREFIX_TOKEN;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import com.alejandrodev.familyfinanceapi.security.context.CustomAuthData;
import com.alejandrodev.familyfinanceapi.security.jwt.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filter that intercepts all incoming HTTP requests to validate the JWT token.
 *
 * This class extends {@link BasicAuthenticationFilter}, which is responsible
 * for integrating HTTP header validation into the Spring Security filter chain.
 */
public class JwtValidationFilter extends BasicAuthenticationFilter {

   private final JwtService jwtService;
   private final ObjectMapper mapper = new ObjectMapper();

   /**
    * Constructor: receives the {@link AuthenticationManager} required for
    * Spring Security to link this filter into the authentication chain.
    *
    * @param authenticationManager the authentication manager provided by Spring Security
    * @param jwtService the service responsible for parsing and validating JWT tokens
    */
   public JwtValidationFilter(AuthenticationManager authenticationManager, JwtService jwtService) {
      super(authenticationManager);
      this.jwtService = jwtService;
   }

   /**
    * This method is executed for every HTTP request intercepted by the filter.
    *
    * 
    * Extracts the JWT token from the Authorization header.</li>
    * Validates the token’s signature and expiration date.</li>
    * If valid, builds an {@link Authentication} object and stores it in the SecurityContext.</li>
    * If invalid, returns a 401 (Unauthorized) response with a JSON error message.</li>
    * 
    *
    * @param request the HTTP request
    * @param response the HTTP response
    * @param chain the filter chain
    * @throws IOException if an input or output error occurs
    * @throws ServletException if a servlet-specific error occurs
    */
   @Override
   protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
         throws IOException, ServletException {

      String path = request.getServletPath();

      if (path.equals("/api/auth/login") || path.equals("/api/auth/register") || path.equals("/api/auth/verify-email") || path.equals("/api/reset-password") || path.equals("/api/family-member-invitations/register")) {
         chain.doFilter(request, response);
         return;
      }

      // Obtenemos el valor del header "Authorization"
      String header = request.getHeader(HEADER_AUTHORIZATION);

      // Si la cabecera es nula o no empieza con "Bearer ", se ignora el filtro y continúa la cadena
      if (header == null || !header.startsWith(PREFIX_TOKEN)) {
         chain.doFilter(request, response);
         return;
      }

      // Extraemos el token eliminando el prefijo "Bearer "
      String token = header.replace(PREFIX_TOKEN, "");

      try {
         // Parseamos y validamos el token JWT
         if (jwtService.validateToken(token)) {
            // Recuperamos los roles/authorities que venían embebidos en el token
            List<String> roles = jwtService.extractRoles(token);
            
            // Recuperamos todos los datos embebidos en el token
            String username = jwtService.extractUsername(token);
            String email = jwtService.extractEmail(token);
            UUID userId = jwtService.extractUserId(token);

            // Inicializamos los ids de family y family member como null
            UUID familyId = null;
            UUID familyMemberId = null;

            // Si no es admin, obtenemos los ids correspondientes
            if(!roles.contains("ROLE_ADMIN")){
               familyId = jwtService.extractFamilyId(token);
               familyMemberId = jwtService.extractFamilyMemberId(token);
            }
            
            // Creamos nuestro objeto CustomAuthData con id, username y roles
            CustomAuthData authData = new CustomAuthData(userId, username, email, familyId, familyMemberId, roles);

            // Convertimos roles a GrantedAuthority para Spring Security
            List<GrantedAuthority> authorities = roles.stream()
                  .map(SimpleGrantedAuthority::new)
                  .collect(Collectors.toList());

            // Creamos la autenticación y la guardamos en el contexto
            UsernamePasswordAuthenticationToken authentication =
                  new UsernamePasswordAuthenticationToken(authData, null, authorities);

            // Guardamos la autenticación en el contexto actual
            SecurityContextHolder.getContext().setAuthentication(authentication);
         }

         // Continuamos con la cadena de filtros
         chain.doFilter(request, response);

      } catch (JwtException e) {
         // Si hay cualquier error (firma incorrecta, token expirado, manipulación, etc.)
         // devolvemos un error 401 (Unauthorized) con un JSON explicativo
         response.setStatus(HttpStatus.UNAUTHORIZED.value());
         response.setContentType(CONTENT_TYPE);

         Map<String, String> error = new HashMap<>();
         error.put("message", "Invalid or expired token");
         error.put("error", e.getMessage());

         mapper.writeValue(response.getWriter(), error);
      }
   }

   
}
