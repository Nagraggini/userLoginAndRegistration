[Spring Boot Project Structure for Real-World Applications (Best Practices)](https://www.youtube.com/watch?v=-tjlDhjCrMo&list=PLe4o91HFEtAL0eV8S0iTdXwbFcjK1-8QA&index=3)

SpringBoot alapok:

1. Controller
2. Services
3. Repository
4. Entity

Egy igazi backned rendszerben, nem csak egy funkció van, hanem rengeteg. Pl.: users, orders, payment, subscription, admin stb.

A tutorial projekt bemutatja a funkciókat több csomagban szétszórva. Az üzleti appokban, nem controller, services, repository-k szerint vannak csoportosítva a csomagok, hanem funkciók szerint (order, product, subscription, user).

A user-en belül lehet API, vagy controller, application, domain, business logic.

Például:

![alt text](structure.png)

Így könnyebb megérteni és skálázni.

A programozásban a scale (skálázás / skálázhatóság) azt a képességet jelenti, hogy egy rendszer vagy szoftver a növekvő terheléshez (több felhasználó, adat vagy kérés) alkalmazkodni tud anélkül, hogy lelassulna vagy összeomlana

# Annotációk

- @Component (Ez az összes többi annotáció őse (általános sztereotípia). Azt jelzi a Springnek, hogy az adott osztályt Spring Bean-ként kell kezelnie (példányosítania és az ApplicationContext-ben tárolnia), így később bárhova beinjectálható (@Autowired). Nem csak rendelésekre vagy felhasználókra vonatkozik, hanem bármilyen általános segédosztályra, ami nem illik bele a másik három kategóriába.)
- @Service (Az osztályokt jelöljük meg vele, amik az üzleti logikát tartalmazzák.)
- @Repository (Azok az osztályok, amik interaktálnak az adatbázissal.)
- @Controller [Összeköti a HTTP végpontokat (URL-eket) a háttérben futó Java metódusokkal, és eldönti, melyik weboldal (pl. Thymeleaf sablon) jelenjen meg a felhasználónak.]

# HomeController

```java
package com.example.userLoginAndRegistration.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {

    // application.yml fájlból veszi az értéket.
    @Value("${spring.application.name}")
    private String appName;

    @RequestMapping("/")
    public String index() {
        System.out.println("appName: " + appName);
        return "index.html";
    }
}
```
