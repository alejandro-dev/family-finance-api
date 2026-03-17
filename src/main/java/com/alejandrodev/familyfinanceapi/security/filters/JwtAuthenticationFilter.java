package com.alejandrodev.familyfinanceapi.security.filters;

import static com.alejandrodev.familyfinanceapi.security.jwt.JWTConstants.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.alejandrodev.familyfinanceapi.dto.auth.LoginRequest;
import com.alejandrodev.familyfinanceapi.entities.FamilyMember;
import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.repositories.FamilyMemberRepository;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.security.jwt.JwtService;
import com.alejandrodev.familyfinanceapi.security.user.CustomUserDetails;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filter that handles user authentication (login) for JWT-based security.
 * <p>
 * Extends {@link UsernamePasswordAuthenticationFilter} to intercept login requests,
 * validate credentials, and generate a JWT token if authentication is successful.
*/
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

   private AuthenticationManager authenticationManager;
   private final JwtService jwtService;
   private final ObjectMapper mapper = new ObjectMapper();
   private final FamilyMemberRepository familyMemberRepository;
   private final UserRepository userRepository;

   /**
     * Constructor to inject the {@link AuthenticationManager} and {@link JwtService}.
     *
     * @param authenticationManager the authentication manager to validate credentials
     * @param jwtService             the service used to generate JWT tokens
   */
   public JwtAuthenticationFilter(AuthenticationManager authenticationManager, JwtService jwtService, FamilyMemberRepository familyMemberRepository, UserRepository userRepository) {
      this.authenticationManager = authenticationManager;
      this.jwtService = jwtService;
      this.familyMemberRepository = familyMemberRepository;
      this.userRepository = userRepository;
   }

   /**
     * Attempts authentication by reading username and password from the HTTP request.
     * This method is called automatically by Spring Security when a login request is made.
     *
     * @param request  the HTTP request containing login credentials in JSON format
     * @param response the HTTP response
     * @return an {@link Authentication} object if authentication is successful
     * @throws AuthenticationException if authentication fails
   */
   @Override
   public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
         throws AuthenticationException {

      try {
         // Leemos el body JSON
        LoginRequest loginRequest = new ObjectMapper().readValue(request.getInputStream(), LoginRequest.class);

        String email = loginRequest.getEmail();
        String password = loginRequest.getPassword();

        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(email, password);

        return this.authenticationManager.authenticate(authToken);


      } catch (IOException e) {
         // Si hay un error lanzamos una excepción
         throw new RuntimeException("Error reading authentication request", e);
      }
   }

   /**
     * Called when authentication is successful.
     * <p>
     * Generates a JWT token and writes it to the HTTP response, along with
     * additional user information in JSON format.
     *
     * @param request    the HTTP request
     * @param response   the HTTP response
     * @param chain      the filter chain
     * @param authResult the result of successful authentication
     * @throws IOException      if an I/O error occurs
     * @throws ServletException if a servlet error occurs
   */
   @Override
   protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
         Authentication authResult) throws IOException, ServletException {

      // Obtenemos el usuario autenticado (el principal que Spring Security guardó en el Authentication)
      CustomUserDetails user = (CustomUserDetails) authResult.getPrincipal();
      
      // Verificamos si el email del usuario está verificado
      User userEntity = userRepository.findByUsername(user.getUsername()).orElse(null);
      String email = null;
      if (userEntity != null) {
         if(!userEntity.isEmailVerified()) {
            // Email no verificado, rechazamos el login
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(CONTENT_TYPE);
            
            Map<String, String> body = new HashMap<>();
            body.put("error", "Email no verificado");
            body.put("message", "Please verify your email before signing in. Check your inbox.");
            
            mapper.writeValue(response.getWriter(), body);
            return;
         }

         // Comprobamos si el usuario está habilitado
         if(!userEntity.isEnabled()) {
            // Usuario no habilitado, rechazamos el login
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType(CONTENT_TYPE);
            
            Map<String, String> body = new HashMap<>();
            body.put("error", "User not enabled");
            body.put("message", "Your account has been disabled. Contact the administrator for more information.");
            
            mapper.writeValue(response.getWriter(), body);
            return;
         }
         
         email = userEntity.getEmail();
      }
      
      // Inicializamos los ids de family y family member como null
      UUID familyId = null;
      UUID familyMemberId = null;

      // Verificamos si el usuario tiene el rol de admin
      boolean isAdmin = user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

      // Si no es admin, obtenemos los ids correspondientes
      if(!isAdmin) {
         // Consultamos el id del family y del family member del usuario autenticado
         FamilyMember fm = familyMemberRepository.findByUserId(user.getId()).orElse(null);
         familyId = (fm != null) ? fm.getFamily().getId() : null;
         familyMemberId = (fm != null) ? fm.getId() : null;
      }

      // Generamos el token JWT
      String token = jwtService.generateToken(user.getId(), user.getUsername(), email, familyId, familyMemberId, user.getAuthorities());

      // Enviamos el token en la cabecera HTTP de la respuesta (Authorization: Bearer <token>)
      response.addHeader(HEADER_AUTHORIZATION, PREFIX_TOKEN + token);
      response.setContentType(CONTENT_TYPE);

      // Creamos un JSON en el cuerpo de la respuesta con info adicional
      Map<String, Object> body = new HashMap<>();
      body.put("token", token);
      body.put("username", user.getUsername());
      body.put("isAdmin", isAdmin);
      body.put("message", "Login successful!");

      // Si el usuario no es admin, devolvemos información adicional
      /*if(user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
         body.put("isAdmin", true);

      } else {
         body.put("isAdmin", false);
         body.put("familyId", familyId);
         body.put("familyMemberId", familyMemberId);
      }*/

      // Escribimos el JSON en la respuesta HTTP
      mapper.writeValue(response.getWriter(), body);
   }

   /**
     * Called when authentication fails.
     * Writes an error message and status code 401 to the HTTP response in JSON format.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @param failed   the exception that caused authentication failure
     * @throws IOException      if an I/O error occurs
     * @throws ServletException if a servlet error occurs
   */
   @Override
   protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
         AuthenticationException failed) throws IOException, ServletException {

      // Establecemos el código HTTP 401 Unauthorized
      response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      response.setContentType(CONTENT_TYPE);

      // Creamos un JSON en el cuerpo de la respuesta con info adicional
      Map<String, String> body = new HashMap<>();
      body.put("error", "Authentication failed");
      body.put("message", failed.getMessage());

      // Escribimos el JSON en la respuesta HTTP
      mapper.writeValue(response.getWriter(), body);
   }
}
