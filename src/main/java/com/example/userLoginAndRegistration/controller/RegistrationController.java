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

@RestController // Az osztály HTTP-kéréseket kezel.
public class RegistrationController {

    private PasswordEncoder passwordEncoder;
    // private final EmailService emailService;

    private final MyAppUserRepository myAppUserRepository;

    private EmailService emailService;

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
    public ResponseEntity<String> createUser(@RequestBody MyAppUser user) {

        MyAppUser existingAppUser = myAppUserRepository.findByEmail(user.getEmail());

        // Lecsekkoljuk, hogy szerepel-e már az email cím.
        if (existingAppUser != null) {
            if (existingAppUser.isVerified()) {
                return new ResponseEntity<>("User already exist and verified", HttpStatus.BAD_REQUEST);
            } else {
                // Új token beállítása.
                String verificationToken = JwtTokenUtil.generateToken(existingAppUser.getEmail());
                existingAppUser.setVerificationToken(verificationToken);
                myAppUserRepository.save(existingAppUser);
                // Send Email Code
                emailService.sendVerificationEmail(existingAppUser.getEmail(), verificationToken);
                // Így nem kell új email címmel a felhasználónak.
                return new ResponseEntity<>("Verification Email resent, Check your inbox", HttpStatus.OK);
            }
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        String verificationToken = JwtTokenUtil.generateToken(existingAppUser.getEmail());
        user.setVerificationToken(verificationToken);

        myAppUserRepository.save(user);

        // Send Email Code
        emailService.sendVerificationEmail(user.getEmail(), verificationToken);

        return new ResponseEntity<>("Registration successfull! Please Verify ypur Email", HttpStatus.OK);
    }

}