package com.example.alumini.security;

import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit testi za PU17: kdo sme urejati ali brisati album.
 * Pravilo: lastnik ali administrator; album brez lastnika samo administrator.
 * Razred Pravice nima odvisnosti od baze, zato mocki niso potrebni.
 */
class PraviceTest {

    private Albumi aninAlbum;

    // Pomožna metoda: prijavljen uporabnik z danim imenom in vlogo.
    private static Authentication prijavljen(String ime, String vloga) {
        return new TestingAuthenticationToken(ime, null, "ROLE_" + vloga);
    }

    // Pred vsakim testom: album, katerega lastnica je uporabnica "ana".
    @BeforeEach
    void pripravi() {
        User ana = new User("ana", "ana@alumini.si", "geslo");
        aninAlbum = new Albumi(1, "Maturantski izlet", "Opis", "PUBLIC");
        aninAlbum.setLastnik(ana);
    }

    // Test 1 (pozitiven): lastnica sme urejati svoj album.
    @Test
    @DisplayName("Lastnik sme urejati svoj album")
    void lastnikSmeUrejati() {
        assertDoesNotThrow(() -> Pravice.preveriUrejanjeAlbuma(aninAlbum, prijavljen("ana", "USER")));
    }

    // Test 2 (pozitiven, PU17): administrator sme urejati album drugega uporabnika.
    @Test
    @DisplayName("Administrator sme urejati tuj album")
    void administratorSmeUrejatiTujAlbum() {
        Authentication admin = prijavljen("admin", "ADMIN");

        assertTrue(Pravice.jeAdmin(admin));
        assertDoesNotThrow(() -> Pravice.preveriUrejanjeAlbuma(aninAlbum, admin));
    }

    // Test 3 (negativen): drug navaden uporabnik ne sme urejati tujega albuma -> 403.
    @Test
    @DisplayName("Drug uporabnik ne sme urejati tujega albuma (403)")
    void drugUporabnikNeSmeUrejati() {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> Pravice.preveriUrejanjeAlbuma(aninAlbum, prijavljen("bojan", "USER")));

        assertEquals(HttpStatus.FORBIDDEN, napaka.getStatusCode());
    }

    // Test 4 (negativen): album brez lastnika (ustvarjen pred uvedbo lastništva)
    // lahko ureja samo administrator; navaden uporabnik dobi 403.
    @Test
    @DisplayName("Album brez lastnika ureja samo administrator")
    void albumBrezLastnika() {
        Albumi brezLastnika = new Albumi(2, "Star album", "", "PRIVATE");

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> Pravice.preveriUrejanjeAlbuma(brezLastnika, prijavljen("ana", "USER")));

        assertEquals(HttpStatus.FORBIDDEN, napaka.getStatusCode());
        assertDoesNotThrow(() -> Pravice.preveriUrejanjeAlbuma(brezLastnika, prijavljen("admin", "ADMIN")));
    }

    // Test 5 (negativen): neprijavljen obiskovalec (Authentication == null) dobi 401.
    @Test
    @DisplayName("Neprijavljen obiskovalec ne sme urejati albuma (401)")
    void neprijavljenNeSmeUrejati() {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> Pravice.preveriUrejanjeAlbuma(aninAlbum, null));

        assertEquals(HttpStatus.UNAUTHORIZED, napaka.getStatusCode());
        assertFalse(Pravice.jeAdmin(null));
    }
}
