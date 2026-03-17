package com.alejandrodev.familyfinanceapi.security;


import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.alejandrodev.familyfinanceapi.repositories.FamilyMemberRepository;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.security.filters.JwtAuthenticationFilter;
import com.alejandrodev.familyfinanceapi.security.filters.JwtValidationFilter;
import com.alejandrodev.familyfinanceapi.security.handlers.CustomAccessDeniedHandler;
import com.alejandrodev.familyfinanceapi.security.handlers.CustomAuthenticationEntryPoint;
import com.alejandrodev.familyfinanceapi.security.jwt.JwtService;

/**
 * Configuration class for Spring Security.
 * Sets up authentication, JWT filters, password encoding, and HTTP security rules.
*/
@Configuration
@EnableMethodSecurity(prePostEnabled = true) // Habilita @PreAuthorize y @PostAuthorize en los controllers
public class SecurityConfig {

   private AuthenticationConfiguration authenticationConfiguration;
   private JwtService jwtService;
   private final FamilyMemberRepository familyMemberRepository;
   private final UserRepository userRepository;

   /**
     * Constructor to inject dependencies.
     *
     * @param authenticationConfiguration Spring's authentication configuration
     * @param jwtService                  JWT service for token handling
   */
   public SecurityConfig(AuthenticationConfiguration authenticationConfiguration, JwtService jwtService, FamilyMemberRepository familyMemberRepository, UserRepository userRepository) {
      this.authenticationConfiguration = authenticationConfiguration;
      this.jwtService = jwtService;
      this.familyMemberRepository = familyMemberRepository;
      this.userRepository = userRepository;
   }

   /**
     * Exposes the AuthenticationManager bean to authenticate users.
     *
     * @return configured AuthenticationManager
     * @throws Exception if configuration fails
   */
   @Bean
   AuthenticationManager authenticationManager() throws Exception {
      return authenticationConfiguration.getAuthenticationManager();
   }

   /**
     * Defines the PasswordEncoder bean used for encrypting passwords.
     *
     * @return BCryptPasswordEncoder
   */
   @Bean
   PasswordEncoder passwordEncoder() {
      return new BCryptPasswordEncoder();
   }

   /**
     * Configures the HTTP security filter chain.
     *
     * @param http HttpSecurity object
     * @return configured SecurityFilterChain
     * @throws Exception if there is a configuration error
     */
   @Bean
   SecurityFilterChain filterChain(HttpSecurity http, CustomAccessDeniedHandler accessDeniedHandler, CustomAuthenticationEntryPoint authenticationEntryPoint) throws Exception {
      // Obtenemos el AuthenticationManager
      AuthenticationManager authManager = authenticationManager();

       // Creamos el filtro y le asignamos la URL de login
       JwtAuthenticationFilter jwtAuthFilter = new JwtAuthenticationFilter(authManager, jwtService, familyMemberRepository, userRepository);
       jwtAuthFilter.setFilterProcessesUrl("/api/auth/login");

      http
         // Desactivamos CSRF porque usamos tokens JWT (stateless)
         .csrf(csrf -> csrf.disable())

         // Configuramos el filtro de CORS
         .cors(cors -> cors.configurationSource(corsConfigurationSource()))

         // Configuramos la sesión como stateless
         .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

         // Configuración de rutas públicas y protegidas
         .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/auth/verify-email").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/reset-password").permitAll()
            .requestMatchers(HttpMethod.PUT, "/api/reset-password").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/family-member-invitations/register").permitAll()
            .requestMatchers("/error").permitAll()
            .anyRequest().authenticated()
         )

         // Configuramos el handler personalizado para AccessDeniedException (403) y AuthenticationException (401)
        .exceptionHandling(ex -> ex
            // Handler para usuarios no autenticados (401)
            .authenticationEntryPoint(authenticationEntryPoint)

            // Handler para usuarios autenticados pero sin permisos (403)
            .accessDeniedHandler(accessDeniedHandler)
        )

         // Añadimos filtro de autenticación JWT (login)
         .addFilterAt(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)

         // Añadimos filtro de validación JWT en cada request
         .addFilterBefore(new JwtValidationFilter(authManager, jwtService), UsernamePasswordAuthenticationFilter.class);
         // .addFilterBefore(new JwtValidationFilter(authManager, jwtService), UsernamePasswordAuthenticationFilter.class);

      return http.build();
   }

   // Otra manera de añadir configuración CORS de forma global en la aplicación
   @Bean
   CorsConfigurationSource corsConfigurationSource() {
      CorsConfiguration config = new CorsConfiguration();
      
      // Permitimos los orígenes del frontend
      config.setAllowedOriginPatterns(List.of("http://localhost:3000"));
      config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
      config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
      config.setAllowCredentials(true);

      UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
      source.registerCorsConfiguration("/**", config);
      return source;
   }

   /*@Bean
   FilterRegistrationBean<CorsFilter> corsFilter(CorsConfigurationSource source) {
      FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));   
      bean.setOrder(Ordered.HIGHEST_PRECEDENCE); // se ejecuta antes que otros filtros
      return bean;
   }*/
}
