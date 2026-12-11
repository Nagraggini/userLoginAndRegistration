package com.example.userLoginAndRegistration.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.userLoginAndRegistration.model.MyAppUserService;

import lombok.AllArgsConstructor;

@Configuration // Jelezzük, hogy az osztály konfigurációs beállításokat tartalmaz.
@AllArgsConstructor
@EnableWebSecurity // Bekapcsolja a Spring Security webes biztonsági funkcióit az alkalmazásban.
public class SecurityConfig {

    private final MyAppUserService appUserService;

    @Bean
    public UserDetailsService userDetailsService() {
        return appUserService;
    }

    /**
     * Ez a Spring Security egyik beépített hitelesítési szolgáltatója.
     * 
     * @return
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        // Megadjuk neki, honnan kérje le a felhasználót.
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(appUserService);
        /*
         * Megadjuk neki a jelszó-ellenőrzés módját.
         * Itt a BCrypt kerül képbe.
         * A Spring Security összehasonlítja a bejelentkezéskor megadott jelszót az
         * adatbázisban tárolt hash-elt jelszóval.
         * Fontos: a BCrypt nem visszafejti a jelszót, hanem ellenőrzi, hogy egyeznek-e.
         */
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Ez a metódus építi fel azt a biztonsági szűrőláncot (SecurityFilterChain),
     * amelyen minden beérkező HTTP-kérés áthalad. A @Bean annotáció miatt a Spring
     * automatikusan kezeli és alkalmazza ezt a beállítást.
     * 
     * @param httpSecurity
     * @return
     * @throws Exception
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                // Egyedi bejelentkező oldal.
                .formLogin(httpForm -> {
                    // A Spring alapértelmezett, beépített bejelentkező felülete helyett a saját
                    // /login útvonalon található oldaladat használja.
                    httpForm.loginPage("/login")
                            // Magát a bejelentkező oldalt bárki megnyithatja hitelesítés nélkül (különben
                            // senki nem tudna belépni).
                            .defaultSuccessUrl("/index", true)
                            .failureUrl("/login?error")
                            .permitAll();
                })

                // Megmondjuk, hogy melyik felhasználó mit tud elérni.
                .authorizeHttpRequests(registry -> {
                    // Ezeket az útvonalakat bejelentkezés nélkül is el lehet érni. A /** jelenti az
                    // adott mappa összes almappáját és fájlját (így betöltődnek a stíluslapok, a
                    // JavaScript fájlok, és működnek például a regisztrációs végpontok a /req/
                    // alatt).
                    registry.requestMatchers("/login", "/error", "/req/**", "/css/**", "/js/**").permitAll();
                    registry.anyRequest().authenticated();
                })
                .build();
    }
}
