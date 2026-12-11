# Spring Boot : User Login and Registration Tutorial

https://www.youtube.com/watch?v=X7pGCmVxx10&list=PLe4o91HFEtAL0eV8S0iTdXwbFcjK1-8QA&index=5

https://github.com/Alanlands1/springbootBackend/

https://start.spring.io/

A projekt létrehozása után ezzel csekkolhatod, hogy minden rendben van-e, terminálba: ` mvn clean install -U`

A pom.xml-be a dependecies részre hozzáadtam ezt:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional> <!--Csak fejlesztés alatt van bekapcsolva, éles környezetben automatikusan kikapcsol.-->
</dependency>
```

Automatikusan újra indítja a konfigurációt, ha elmented a fájl, a frontend fájlok is rögtön frissülnek.

A resource mappában lévő application.properties fájl típusa lehet yml is akár.

Az application.properties-ban lehet megváltoztatni a portot is, hogy melyik porton fusson az alkalmazás.
pl.: server.port=8081

# Futtatás

Terminálban: `mvn spring-boot:run`

Böngészőben: `http://localhost:8088/login`

# PostgreSQL adatbázis beállítása

https://www.enterprisedb.com/downloads/postgres-postgresql-downloads

Telepítsd, utána indítsd el a pgAdmin-t. Láthatod, hogy milyen adatbázisok vannak a gépeden.

cmd-ben `psql -U postgres -p 5432 -h localhost`

Megjelenik, hogy `postgres-#` akkor sikerült belépni az adatbázisba.
Ezzel ki lehet listázni az összes adatbázist, ami a gépen van: `\l`

`CREATE DATABASE registration;`

Utána a `\l`-el csekkold le, hogy tényleg létrejött.
`exit`-el tudsz kilépni belőle.

Ezután, amikor elindítod az alkalmazást (`mvn spring-boot:run`) a Spring Security alapértelmezett bejelentkezési felülete fog megjelenni.

# Spring Security alapkonfiguráció

Konfiguráljuk a Spring Security-t, hogy a saját bejelentkező felület jelenjen meg.

SecurityConfig osztályt hozzuk létre.
Tartalma:

```java
package com.example.userLoginAndRegistration.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration // Jelezzük, hogy az osztály konfigurációs beállításokat tartalmaz.
@EnableWebSecurity // Bekapcsolja a Spring Security webes biztonsági funkcióit az alkalmazásban.
public class SecurityConfig {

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
                // Egyedi bejelentkező oldal.
                .formLogin(httpForm -> {
                    // A Spring alapértelmezett, beépített bejelentkező felülete helyett a saját
                    // /login útvonalon található oldaladat használja.
                    httpForm.loginPage("/login")
                            // Magát a bejelentkező oldalt bárki megnyithatja hitelesítés nélkül (különben
                            // senki nem tudna belépni).
                            .permitAll();
                })

                // Megmondjuk, hogy melyik felhasználó mit tud elérni.
                .authorizeHttpRequests(registry -> {
                    //Ezeket az útvonalakat bejelentkezés nélkül is el lehet érni. A /** jelenti az adott mappa összes almappáját és fájlját (így betöltődnek a stíluslapok, a JavaScript fájlok, és működnek például a regisztrációs végpontok a /req/ alatt).
                    registry.requestMatchers("/req/**", "/css/**", "/js/**").permitAll();
                    registry.anyRequest().authenticated();
                })
                .build();
    }
}
```

A html fájlokat a templates mappá rakjuk, a css és js fájlokat meg a static mappába, így átláthatóbb lesz a projekt.

Ha a pom.xml-t módosítod, akkor a `mvn clean install` érdemes lefutattni a terminálban, hogy letöltse a szükséges függőségeket.

A controller mappába hozzuk létre ezt az osztályt: ContentController

```java
package com.example.userLoginAndRegistration.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Összeköti a HTTP végpontokat (URL-eket) a háttérben futó Java metódusokkal,
 * és eldönti, melyik weboldal (pl. Thymeleaf sablon) jelenjen meg a
 * felhasználónak.
 */
@Controller
public class ContentController {

    @GetMapping("/login")
    public String login() {
        return "login"; // Utasítást a Thymeleaf sablonmotornak: "Keresd meg a
                        // src/main/resources/templates/ mappában a login.html fájlt, dolgozd fel, és
                        // küldd el a böngészőnek.
    }

    @GetMapping("/req/signup")
    public String signup() {
        return "signup";
    }

}
```

Terminálba: `mvn spring-boot:run`

Ezek az oldalak már meg fognak jelenni:
http://localhost:8088/req/signup

http://localhost:8088/login

# Adat model készítése

MyAppUser osztályt hozzuk létre a model package-ben.

```java
package com.example.userLoginAndRegistration.model;

// A JPA (Jakarta Persistence) annotációk importálása az adatbázis-kezeléshez
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter // Lombok: automatikusan legenerálja az összes mezőhöz a getter metódusokat a
        // háttérben
@Setter // Lombok: automatikusan legenerálja az összes mezőhöz a setter metódusokat
@Entity // Jelzi a Springnek/JPA-nak, hogy ez az osztály egy adatbázis táblát
        // reprezentál
@Table(name = "my_app_user") // Megadja a tábla pontos nevét (a sima "user" sok adatbázisban foglalt
                             // kulcsszó)
public class MyAppUser {

    @Id // Ez a mező lesz a tábla elsődleges kulcsa (Primary Key)
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Az adatbázis automatikusan növeli az értékét (Auto-Increment)
    private Long id;

    // nullable = false: nem lehet üres (NOT NULL)
    // unique = true: nem lehet két egyforma felhasználónév az adatbázisban
    @Column(nullable = false, unique = true)
    private String username;

    // Az e-mail cím is kötelező és egyedinek kell lennie
    @Column(nullable = false, unique = true)
    private String email;

    // A jelszó kötelező, de nyilván nem kell egyedinek lennie (két embernek lehet
    // ugyanaz a jelszava)
    @Column(nullable = false)
    private String password;
}
```

Terminálba: `mvn spring-boot:run`

Ilyet fogunk látni a terminálban:

```bash
Hibernate:
    create table my_app_user (
        id bigint generated by default as identity,
        email varchar(255) not null,
        password varchar(255) not null,
        username varchar(255) not null,
        primary key (id)
    )
```

A Hibernate létrehozza a táblát az adatbázisban.

# Repository és Service réteg

MyAppUserRepository interfész és MyAppUserService osztály.

```java
package com.example.userLoginAndRegistration.model;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository // Interaktálni fog az adatbázissal.
// A MyAppUserRepository a JpaRepository-ból örökli az adatbázis-műveleteket.
// Ez egy olyan interfész, amelyen keresztül hozzáférsz a felhasználók
// adatbázisban tárolt adataihoz.
public interface MyAppUserRepository extends JpaRepository<MyAppUser, Long> {
    /*
     * Nem class a típusa, mert a Spring Data JPA automatikusan elkészíti az
     * interfész megvalósítását. Neked nem kell megírnod az SQL-lekérdezéseket az
     * alapműveletekhez.
     */

    // Az Optional arra szolgál, hogy kezelni tudd azt az esetet, amikor a keresett
    // felhasználó nem létezik.
    Optional<MyAppUser> findByUsername(String username);

    MyAppUser findByEmail(String email);
}
```

```java
package com.example.userLoginAndRegistration.model;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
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
```

# Hitelesítés és regisztráció megvalósítása

## CSRF kikapcsolása

A CSRF (Cross-Site Request Forgery – webhelyek közötti kéréshamisítás) egy olyan biztonsági rés és támadástípus, amely ellen a Spring Security alapértelmezetten védi az alkalmazásodat. Jelenleg () azért kapcsoljuk ki, mert fejlesztés közben megakasztja a sima JSON alapú POST kéréseket (pl. a regisztrációt).

1. MyAppUserRepository – adatbázis-műveletek.
2. MyAppUserService – megkeresi a felhasználót, és UserDetails objektumot készít belőle.
3. SecurityConfig – beállítja, hogyan történjen a hitelesítés és az alkalmazás védelme.

SecurityConfig osztály módosítása:

```java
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
         *
         * A Spring Security összehasonlítja a bejelentkezéskor megadott jelszót az
         * adatbázisban tárolt hash-elt jelszóval.
         *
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
```

Terminálba: `mvn spring-boot:run`

Amikor megpróbálunk bejelentkezni, akkor ilyet fogunk látni a terminálban:

```bash
Hibernate:
    select
        mau1_0.id,
        mau1_0.email,
        mau1_0.password,
        mau1_0.username
    from
        my_app_user mau1_0
    where
        mau1_0.username=?
```

Még nincsen semmi sem részletezve az adatbázisban.

# Jelszavak titkosítása és átirányítások

RegistrationController osztályt hozzuk létre a controller package-ben.

```java
package com.example.userLoginAndRegistration.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.userLoginAndRegistration.model.MyAppUser;
import com.example.userLoginAndRegistration.model.MyAppUserRepository;

@RestController // Az osztály HTTP-kéréseket kezel.
public class RegistrationController {

    // private final PasswordEncoder passwordEncoder;
    // private final EmailService emailService;

    private final MyAppUserRepository myAppUserRepository;

    public RegistrationController(MyAppUserRepository myAppUserRepository) {
        this.myAppUserRepository = myAppUserRepository;
    }

    /**
     * Ez azt jelenti, hogy a Controller a következő HTTP-kérést fogadja:
     * POST /req/signup
     * Content-Type: application/json
     */
    @PostMapping(value = "/req/signup", consumes = "application/json")
    // A @RequestBody segítségével a Spring ezt automatikusan átalakítja egy
    // MyAppUser Java objektummá.
    public MyAppUser createUser(@RequestBody MyAppUser user) {

        System.out.println("Sikeres regisztráció: " + user.getEmail());
        return myAppUserRepository.save(user);
    }

}
```

Terminálba: `mvn spring-boot:run`

Böngészőben ezt nyisd meg: `http://localhost:8088/req/signup`

Regisztrálj be egy új felhasználót.

cmd-ben `psql -U postgres -p 5432 -h localhost`
`\c registration`
`SELECT * FROM my_app_user;`

Meg kell jelennie az új felhasználónak.

## Beállítjuk, hogy a jelszó ne legyen látható az adatbázisban

SecurityConfig osztyált ki kell egészíteni ezzel a metódussal:

```java
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
```

RegistrationController osztályt le kell cserélni erre:

```java
package com.example.userLoginAndRegistration.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.userLoginAndRegistration.model.MyAppUser;
import com.example.userLoginAndRegistration.model.MyAppUserRepository;

@RestController // Az osztály HTTP-kéréseket kezel.
public class RegistrationController {

    private PasswordEncoder passwordEncoder;
    // private final EmailService emailService;

    private final MyAppUserRepository myAppUserRepository;

    public RegistrationController(
            MyAppUserRepository myAppUserRepository,
            PasswordEncoder passwordEncoder) {

        this.myAppUserRepository = myAppUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Ez azt jelenti, hogy a Controller a következő HTTP-kérést fogadja:
     * POST /req/signup
     * Content-Type: application/json
     */
    @PostMapping(value = "/req/signup", consumes = "application/json")
    // A @RequestBody segítségével a Spring ezt automatikusan átalakítja egy
    // MyAppUser Java objektummá.
    public MyAppUser createUser(@RequestBody MyAppUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return myAppUserRepository.save(user);
    }

}
```

Utána az adatbázisban nem fog látszódni a jelszó, csak a hash-elt változata.

# Főoldal beállítása

index.html fájlt másold be a megfelelő helyre.

ContentController osztályt egészítsd ki ezzel a metódussal:

```java
  @GetMapping("/index")
    public String home(){
        return "index";
    }
```

A SecurityConfig osztályban be kell állítanunk, hogy a bejelentkezés utána felhasználónál egyből megnyíljon a landing page. A securityFilterChain metódusban:

```java
 httpForm.loginPage("/login")
                            // Magát a bejelentkező oldalt bárki megnyithatja hitelesítés nélkül (különben
                            // senki nem tudna belépni).
                            .defaultSuccessUrl("/index", true)
                            .permitAll();
```

A true miatt sikeres bejelentkezés után mindig az /index oldalra irányít.

Futtasd az alkalmazást nézd meg, hogy működik-e.

# Egyedi error oldal beállítása

resource/public/error/404.html

Indítsd el az alkalmazást, majd erre keres rá `http://localhost:8088/test`

Ennek kell megjelennie:
404 Not Found
Sorry, the page you are looking for might be in another castle.

# Hibás bejelentkezés esetén beállítjuk a visszajelzést

Login HTML módosítása

A h1 cím alá illesszük be ezt:

```html
<div th:if="${param.error}" class="error-message">Bad credentials!</div>
```

SecurityConfig osztály módosítása:

```java
.formLogin(httpForm -> {
    httpForm
        .loginPage("/login")
        .defaultSuccessUrl("/index", true)
        .failureUrl("/login?error")
        .permitAll();
})
```

# Email validáció, elfelejtett jelszó és JWT Token

## Email validáció

### Módosítjuk a modelt

A MyAppUser osztályt ki kell egészíteni email validációval és jelszó reset beállítással.

- verificationtoken
- isverified
- resettoken

Ha valaki regisztrál az oldalra, akkor a backend készít egy egyedi tokent a számára. A tokent az adatbázisban tároljuk el és kiküldjük emailben. Pl.: http://domain.com/token=abcefg
Amikor a felhazsnáló rákattint a linkre, akkor az applikáció megkapja a token az urlből és lecsekkolja, hogy szerepel-e a token az adatbázisban. Ha egyezik a token, akkor a fiók validált lesz (isverified=true).

MyAppUser osztályt egészítsd ki ezekkel:

```java
private String verificationToken;
        private boolean isVerified;

        @Column(name = "reset_token")
        private String resetToken;

        public boolean isVerified() {
                return isVerified;
        }
```

### Email validáció beállítása

Nem lehet, majd hamis email címmel regisztrálni.

MyAppUserRepository interfészben kell ezt megadni első körben:

```java
    MyAppUser findByEmail(String email);
```

RegistrationController osztályt kell ehhez módosítani.

Az application.yml fájlt ki kell egészíteni ezzel:

```yml
mail:
  host: smtp.gmail.com
  port: 587
  username: ${MAIL_USERNAME}
  password: ${MAIL_PASSWORD}
  protocol: smtp
  properties:
    mail:
      smtp:
        auth: true
        starttls:
          enable: true
```

Nem mindegy, hogy hova másolod és a behúzások is számítanak.

TLS-t beállítjuk.

TLS: E-mail verifikációnál (e-mail-címek valódiságának ellenőrzésénél) a TLS (Transport Layer Security) egy biztonsági protokoll, amely titkosítja a kapcsolatot az ellenőrzést végző rendszer és a címzett levelezőszervere között.

#### smtp gmail beállítása

Kell egy gmail-es fiók.

https://myaccount.google.com/
Kapcsold be rajta a kétlépcsős azonosítást.

Alkalmazásjelszavak

Add meg az alkalmazás nevét.
Utána látni fogsz egy jelszót.

Hozd létre a .env fájlt a projekt gyökerében:

```.env
MAIL_USERNAME=sajat.cimed@gmail.com
MAIL_PASSWORD=a16karakteresjelszo
JWT_SECRET=KESOBB_LESZ ERROL_ SZO
```

Add hozzá a .gitignore fájlhoz, hogy véletlenül se töltsd fel GitHubra: .env

## Elfelejtett jelszó

Hozzunk létre egy service package-t benne egy EmailService osztállyal.

## JWT

Mi az a JWT?
A JWT egy digitális token, amely igazolja, hogy egy felhasználó sikeresen hitelesítette magát.

Például:

1. A felhasználó bejelentkezik.
2. A szerver ellenőrzi a felhasználónevet és jelszót.
3. Ha minden rendben, a szerver generál egy JWT tokent.
4. A kliens eltárolja a tokent.
5. A következő kéréseknél elküldi a tokent.
6. A szerver ellenőrzi a tokent, és az alapján azonosítja a felhasználót.

Minden alkalmazásindításkor új kulcs generálódik.

Ez azt jelenti, hogy:

- Újraindítás előtt generált tokenek érvénytelenné válnak.
- Több alkalmazáspéldány esetén eltérő kulcsok keletkezhetnek.

Éles alkalmazásban a kulcsot konfigurációból, például környezeti változóból kell betölteni.

pom.xml-t egészítsd ki:

```xml
<!-- JWT API -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.11.5</version>
</dependency>

<!-- JWT implementáció -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
</dependency>

<!-- JWT JSON feldolgozás -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.11.5</version>
    <scope>runtime</scope>
</dependency>
```

JWT token generáláse PowerShell-ben:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

A .env fájlba másold be a generált kulcsot.

Az application.yml fájlt ki kell egészíteni ezzel:

```yml
# JWT beállítások
jwt:
  secret: ${JWT_SECRET}
```

Terminálba: `mvn clean install`
A utils package-be hozd létre a JwtTokenUtil osztályt. Ez lesz a biztosági réteg (security layer).

controller package-ben hozd létre a VerificationController osztályt.

# Debugging

Ezek az osztályok ki lettek javítva:
RegistrationController
VerificationController
MyAppUser
MyAppUserRepository
JwtTokenUtil

Terminálba: `mvn clean compile`

Env fájl betöltése PowerShellből:

Navigálj el a projekt mappáig.

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^\s*([^#][^=]*)=(.*)$') {
        $name = $matches[1].Trim()
        $value = $matches[2].Trim()
        [Environment]::SetEnvironmentVariable($name, $value, "Process")
    }
}
```

Ellenőrzés:

```powershell
$env:MAIL_USERNAME
$env:MAIL_PASSWORD
$env:JWT_SECRET
```

Majd ugyanebben a PowerShell-ablakban indítsd:
`mvn spring-boot:run`

pgAdmin-ban:

Tábla adatainak kilistázása:

```sql
SELECT * FROM my_app_user;
```
