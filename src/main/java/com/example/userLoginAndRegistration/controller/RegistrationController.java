
package com.example.userLoginAndRegistration.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.userLoginAndRegistration.model.MyAppUser;
import com.example.userLoginAndRegistration.model.MyAppUserRepository;
import com.example.userLoginAndRegistration.service.EmailService;
import com.example.userLoginAndRegistration.utils.JwtTokenUtil;

@RestController
public class RegistrationController {

    private final PasswordEncoder passwordEncoder;
    private final MyAppUserRepository myAppUserRepository;
    private final EmailService emailService;
    private final JwtTokenUtil jwtTokenUtil;

    public RegistrationController(
            MyAppUserRepository myAppUserRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            JwtTokenUtil jwtTokenUtil) {

        this.myAppUserRepository = myAppUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    /**
     * POST /req/signup
     * Új felhasználó regisztrációja.
     */
    @PostMapping(value = "/req/signup", consumes = "application/json")
    public ResponseEntity<String> createUser(@RequestBody MyAppUser user) {

        MyAppUser existingAppUser = myAppUserRepository.findByEmail(user.getEmail());

        // Ellenőrizzük, hogy létezik-e már az e-mail-cím.
        if (existingAppUser != null) {

            if (existingAppUser.isVerified()) {
                return new ResponseEntity<>(
                        "User already exists and verified",
                        HttpStatus.BAD_REQUEST);
            } else {

                // Új megerősítő token generálása.
                String verificationToken = jwtTokenUtil.generateToken(existingAppUser.getEmail());

                existingAppUser.setVerificationToken(verificationToken);
                myAppUserRepository.save(existingAppUser);

                // Megerősítő e-mail újraküldése.
                emailService.sendVerificationEmail(
                        existingAppUser.getEmail(), verificationToken);

                return new ResponseEntity<>(
                        "Verification email resent. Check your inbox.",
                        HttpStatus.OK);
            }
        }

        // Ellenőrizzük, hogy létezik-e már a felhasználónév.
        if (myAppUserRepository.findByUsername(user.getUsername()).isPresent()) {
            return new ResponseEntity<>(
                    "Username already exists!",
                    HttpStatus.BAD_REQUEST);
        }

        // Új felhasználó jelszavának BCrypt-kódolása.
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Megerősítő token generálása.
        String verificationToken = jwtTokenUtil.generateToken(user.getEmail());

        user.setVerificationToken(verificationToken);

        myAppUserRepository.save(user);

        // Megerősítő e-mail küldése.
        emailService.sendVerificationEmail(
                user.getEmail(), verificationToken);

        return new ResponseEntity<>(
                "Registration successful! Please verify your email.",
                HttpStatus.CREATED);
    }
}
