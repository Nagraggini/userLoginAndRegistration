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

    @GetMapping("/index")
    public String home() {
        return "index";
    }

}
