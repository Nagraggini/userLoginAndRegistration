package com.example.userLoginAndRegistration.model;

import java.util.Optional;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;

/**
 * 
 * Ez egy híd a SpringSecurity és a az autentifikáció között.
 */
@Service // Ezzel jelezzük, hogy ez egy szolgáltatás és elérhető lesz számára a függőség
         // injektálás. Az interfész biztosítja számára a Spring Securityt.
@AllArgsConstructor
// Ez azt jelenti, hogy a saját szolgáltatásod megvalósítja a Spring Security
// UserDetailsService interfészét. Lombok annotáció létrehozza a
// konstruktort.
public class MyAppUserService implements UserDetailsService {

    private MyAppUserRepository repository;

    /**
     * Ez egy Spring Security által előírt metódus.
     * A bejelentkezés során a Spring Security meghívja ezt a metódust, és átadja
     * neki a bejelentkezéshez megadott felhasználónevet.
     * A bejelentkezés során a Spring Security meghívja ezt a metódust, és átadja
     * neki a bejelentkezéshez megadott felhasználónevet.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // Lekérjük az adatbázisból a felhasználót.
        Optional<MyAppUser> user = repository.findByUsername(username);

        // Ellenőrizzük, hogy létezik-e.
        if (user.isPresent()) {
            var userObj = user.get();
            return User.builder()
                    .username(userObj.getUsername())
                    .password(userObj.getPassword())
                    .build();
        } else {
            throw new UsernameNotFoundException(username);
        }
    }

}
