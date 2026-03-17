package com.alejandrodev.familyfinanceapi.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Helper class used by Jackson to deserialize
 * {@link SimpleGrantedAuthority} objects from JSON included in a JWT token.
 * In a JWT, roles or authorities are usually sent as a JSON array with an "authority" property. Example:
 * 
 *   "authorities": [
 *      { "authority": "ROLE_USER" },
 *      { "authority": "ROLE_ADMIN" }
 *   ]
 * 
 * Jackson requires a constructor annotated with {@link JsonCreator} to map the "authority" property
 * from JSON to the {@link SimpleGrantedAuthority} object. Since SimpleGrantedAuthority does not
 * provide such a constructor, this abstract class acts as a mixin.
*/
public abstract class SimpleGrantedAuthorityJsonCreator {
   
   /**
     * Constructor used by Jackson to reconstruct
     * instances of {@link SimpleGrantedAuthority} from JSON.
     *
     * @param role the value of the "authority" property in the JSON
   */
   @JsonCreator
   public SimpleGrantedAuthorityJsonCreator(@JsonProperty("authority") String role) {
      // No necesita implementación porque actúa como mixin para Jackson
   }
}
