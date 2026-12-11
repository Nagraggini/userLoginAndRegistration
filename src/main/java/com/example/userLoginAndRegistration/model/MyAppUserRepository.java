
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
