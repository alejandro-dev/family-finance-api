package com.alejandrodev.familyfinanceapi.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.stream.Collectors;

@Service
/**
 * Service responsible for generating, validating, and extracting information from JWT tokens.
 * 
 * It uses a secret key to sign tokens and supports adding roles/authorities as claims.
*/
public class JwtService {

   private SecretKey secretKey;
   
   @PostConstruct
   /**
     * Initializes the secret key after the bean is constructed.
     * 
     * In production, it is recommended to load the key from a secure location
     * such as application.properties or an environment variable (Base64 encoded).
   */
   public void init() {
      // En producción, carga desde application.properties (Base64)
      this.secretKey = Keys.hmacShaKeyFor("unaClaveSuperSeguraDeAlMenos32Caracteres!!".getBytes());
   }

   /**
     * Generates a JWT token containing username and roles/authorities.
     *
     * @param username    the username to include in the token's subject
     * @param email       the email to include in the token's subject
     * @param familyId    the family ID to include in the token's subject
     * @param familyMemberId the family member ID to include in the token's subject
     * @param authorities collection of authorities/roles to include in the token
     * @return a signed JWT token as String
   */
   public String generateToken(UUID userId, String username, String email, UUID familyId, UUID familyMemberId, Collection<?> authorities) {
      // Guardamos los roles en una lista
      List<String> roles = authorities.stream().map(Object::toString).collect(Collectors.toList());
      
      // Creamos un mapa de claims con el username, el email, el user id, los roles, el family id, y el family member id
      Map<String, Object> claims = new HashMap<>();
      claims.put("id", userId);
      claims.put("email", email);
      claims.put("roles", roles);
      
      // Si no es un admin, agregamos los claims de familia y familiaMember
      if(!roles.contains("ROLE_ADMIN")) {
         claims.put("familyId", familyId);
         claims.put("familyMemberId", familyMemberId);
      }
      
      // Construimos el token JWT
      return Jwts.builder()
               .subject(username) // asignamos el username como "sub" (subject) del token
               .claims(claims)    // agregamos los claims
               .expiration(new Date(System.currentTimeMillis() + 3600000)) // token válido por 1 hora
               .issuedAt(new Date())  // fecha de emisión
               .signWith(secretKey)  // firmamos con la clave secreta
               .compact();            // construimos el string final del token
   }

   /**
     * Validates the JWT token and returns true if it is correctly signed and not expired.
     *
     * @param token the JWT token to validate
     * @return true if token is valid, false otherwise
   */
   public boolean validateToken(String token) {
      try {
         // Intentamos parsear y verificar la firma del token
         Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
         return true;

      } catch (JwtException | IllegalArgumentException e) {
         // Si hay un error, devolvemos false
         return false;
      }
   }

   /**
     * Extracts the username (subject) from the JWT token.
     *
     * @param token the JWT token
     * @return the username contained in the token
   */
   public String extractUsername(String token) {
      // Parseamos el token y obtenemos el subject
      return Jwts.parser()
               .verifyWith(secretKey)
               .build()
               .parseSignedClaims(token)
               .getPayload()
               .getSubject();
   }

   public String extractEmail(String token) {
      // Parseamos el token y obtenemos el subject
      return Jwts.parser()
               .verifyWith(secretKey)
               .build()
               .parseSignedClaims(token)
               .getPayload()
               .get("email", String.class);
   }

   /**
     * Extracts the roles (authorities) from the JWT token.
     *
     * @param token the JWT token
     * @return a list of role names as Strings
   */
   public List<String> extractRoles(String token) {
      // Parseamos el token y obtenemos los claims
      Claims claims = Jwts.parser()
               .verifyWith(secretKey)
               .build()
               .parseSignedClaims(token)
               .getPayload();

      // Retornamos la lista de roles
      return (List<String>) claims.get("roles");
   }

   /**
     * Returns the secret key used to sign tokens.
     *
     * @return the secret key
   */
   public SecretKey getSecretKey() {
      return secretKey;
   }

   /**
    * Extracts the user ID stored as a custom claim in the JWT token.
    * 
    * During token generation, the user's ID is included as a claim named "id".
    * This method parses the token, validates its signature, and retrieves that value.
    *
    * @param token the JWT token from which to extract the user ID
    * @return the user ID contained in the token as a {@link Long}, or {@code null} if not present
   */
   public UUID extractUserId(String token) {
      Claims claims = Jwts.parser()
            .verifyWith(getSecretKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();

      return parseUuidClaim(claims, "id");
   }

   /**
    * Extracts the family ID stored as a custom claim in the JWT token.
    * 
    * During token generation, the family ID is included as a claim named "familyId".
    * This method parses the token, validates its signature, and retrieves that value.
    *
    * @param token the JWT token from which to extract the family ID (UUID)
    * @return the family ID contained in the token as a {@link UUID}, or {@code null} if not present  
    */
   public UUID extractFamilyId(String token) {
      Claims claims = Jwts.parser()
            .verifyWith(getSecretKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();

      return parseUuidClaim(claims, "familyId");
   }

   /**
    * Extracts the family member ID stored as a custom claim in the JWT token.
    * 
    * During token generation, the family member ID is included as a claim named "familyMemberId".
    * This method parses the token, validates its signature, and retrieves that value.
    *
    * @param token the JWT token from which to extract the family member ID (UUID)
    * @return the family member ID contained in the token as a {@link UUID}, or {@code null} if not present
    */
   public UUID extractFamilyMemberId(String token) {
      Claims claims = Jwts.parser()
            .verifyWith(getSecretKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();

      return parseUuidClaim(claims, "familyMemberId");
   }

   private UUID parseUuidClaim(Claims claims, String claimName) {
      String raw = claims.get(claimName, String.class);
      if (raw == null || raw.isBlank()) return null;
      return UUID.fromString(raw);
   }
}
