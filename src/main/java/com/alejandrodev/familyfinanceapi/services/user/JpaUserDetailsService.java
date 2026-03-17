package com.alejandrodev.familyfinanceapi.services.user;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alejandrodev.familyfinanceapi.entities.User;
import com.alejandrodev.familyfinanceapi.repositories.UserRepository;
import com.alejandrodev.familyfinanceapi.security.user.CustomUserDetails;

/**
 * Service implementation of {@link UserDetailsService} that loads user details
 * from a JPA repository. Used by Spring Security during authentication to fetch
 * user credentials and authorities (roles).
 */
@Service
public class JpaUserDetailsService implements UserDetailsService {

   /**
    * Repository used to fetch {@link User} entities from the database.
    */
   private final UserRepository repository;
   
   /**
     * Constructor to inject the {@link UserRepository}.
     *
     * @param repository the repository to access user data
   */
   public JpaUserDetailsService(UserRepository repository) {
      this.repository = repository;
   }

   /**
    * Locates the user based on the username(email).
    * This method is called by Spring Security during the authentication process.
    * It fetches the {@link User} entity from the database, converts its roles
    * into {@link GrantedAuthority} objects, and returns a Spring Security
    * {@link org.springframework.security.core.userdetails.User} object containing
    * username, password, enabled status, and authorities.
    *
    * @param username the username identifying the user whose data is required. It is the email
    * @return a fully populated {@link UserDetails} object (never null)
    * @throws UsernameNotFoundException if the user does not exist in the database
    */
   @Transactional(readOnly = true)
   @Override
   public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
      // Buscamos el usuario en la bd
      Optional<User> optionalUser = repository.findByEmail(username); // "username" será en realidad el email

      // Comprobamos si existe el username, y si no, lanzamos una excepción
      if(optionalUser.isEmpty()) throw new UsernameNotFoundException(String.format("Email %s no existe en el sistema", username));

      // Recogemos el usuario
      User user = optionalUser.get();

      // Convertimos los roles del usuario a SimpleGrantedAuthority y lo convertimos en una lista
      List<GrantedAuthority> authorities = user.getRoles().stream()
               .map(role -> new SimpleGrantedAuthority(role.getName()))
               .collect(Collectors.toList());

      // Creamos y devolvemos nuestro CustomUserDetails con id, username, password y roles
      return new CustomUserDetails(
               user.getId(),
               user.getUsername(),
               user.getPassword(),
               authorities
      );
      // Creamos un objeto User de Spring Security
      /*return new org.springframework.security.core.userdetails.User(user.getUsername(), 
               user.getPassword(), 
               user.isEnabled(),
               true, // accountNonExpired
               true, // credentialsNonExpired
               true, // accountNonLocked
               authorities // roles
      );*/
   }
}
