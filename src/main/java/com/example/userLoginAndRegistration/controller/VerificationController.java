
package com.example.userLoginAndRegistration.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.userLoginAndRegistration.model.MyAppUser;
import com.example.userLoginAndRegistration.model.MyAppUserRepository;
import com.example.userLoginAndRegistration.utils.JwtTokenUtil;

@RestController
public class VerificationController {

    private final MyAppUserRepository myAppUserRepository;
    private final JwtTokenUtil jwtUtil;

    public VerificationController(
            MyAppUserRepository myAppUserRepository,
            JwtTokenUtil jwtUtil) {

        this.myAppUserRepository = myAppUserRepository;
        this.jwtUtil = jwtUtil;
    }

    /**
     * GET /req/signup/verify?token=...
     * E-mail-cím megerősítése.
     */
    @GetMapping("/req/signup/verify")
    public ResponseEntity<String> verifyEmail(
            @RequestParam("token") String token) {

        // Először ellenőrizzük a tokent.
        if (!jwtUtil.validateToken(token)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Token expired or invalid!");
        }

        // E-mail-cím kinyerése a tokenből.
        String emailString = jwtUtil.extractEmail(token);

        MyAppUser user = myAppUserRepository.findByEmail(emailString);

        if (user == null || user.getVerificationToken() == null) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Token expired or invalid!");
        }

        // Ellenőrizzük, hogy a token megegyezik-e az adatbázisban tárolttal.
        if (!user.getVerificationToken().equals(token)) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Token expired or invalid!");
        }

        // Sikeres megerősítés.
        user.setVerificationToken(null);
        user.setVerified(true);

        myAppUserRepository.save(user);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body("Email successfully verified!");
    }
}
