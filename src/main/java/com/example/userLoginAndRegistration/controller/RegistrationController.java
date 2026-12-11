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