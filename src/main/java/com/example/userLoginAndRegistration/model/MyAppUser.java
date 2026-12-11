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
        @GeneratedValue(strategy = GenerationType.IDENTITY) // Az adatbázis automatikusan növeli az értékét
                                                            // (Auto-Increment)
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

        private String verificationToken;
        private boolean isVerified;

        public String getVerficationToken() {
                return verificationToken;
        }

        public boolean isVerified() {
                return isVerified;
        }
}
