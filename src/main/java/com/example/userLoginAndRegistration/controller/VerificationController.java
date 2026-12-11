package com.example.userLoginAndRegistration.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.userLoginAndRegistration.model.MyAppUserRepository;
import com.example.userLoginAndRegistration.utils.JwtTokenUtil;

@RestController
public class VerificationController {

    private MyAppUserRepository myAppUserRepository;

    private JwtTokenUtil jwtUtil;
    /*
     * @GetMapping("/req/signup/verify")
     * public ResponseEntity verifyEmail(@RequestParam("token") String token) {
     * String emailString = jwtUtil.extractEmail(token);
     * MyAppUser user = myAppUserRepository.findByEmail(emailString);
     * if (user == null || user.getVerficationToken() == null) {
     * return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Token Expired!");
     * }
     * 
     * if (!jwtUtil.validateToken(token) ||
     * !user.getVerficationToken().equals(token)) {
     * return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Token Expired!");
     * }
     * user.setVerficationToken(null);
     * user.setVerified(true);
     * myAppUserRepository.save(user);
     * 
     * return
     * ResponseEntity.status(HttpStatus.CREATED).body("Email successfully verified!"
     * );
     * }
     */
}