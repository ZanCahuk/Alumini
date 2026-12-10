package com.example.alumini.rest;

import com.example.alumini.dao.UserDao;
import com.example.alumini.dto.UrejanjeUporabnikaRequest;
import com.example.alumini.dto.UserDto;
import com.example.alumini.vao.User;
import com.example.alumini.vao.Vloga;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit testi za PU16: administrator ureja uporabniške profile.
 * Baza (UserDao) je nadomeščena z Mockito mockom, zato testi ne potrebujejo PostgreSQL.
 * Vsak test sledi vzorcu: pripravi, izvedi, preveri.
 */
@ExtendWith(MockitoExtension.class)
class AdminUporabnikiControllerTest {

    @Mock private UserDao userDao;

    @InjectMocks private AdminUporabnikiController controller;

    // Prijavljeni administrator, ki izvaja spremembe.
    private final Authentication admin = new TestingAuthenticationToken("admin", null, "ROLE_ADMIN");

    private User ana;

    // Pred vsakim testom: navaden uporabnik "ana" z ID 2, ki obstaja v "bazi".
    @BeforeEach
    void pripravi() {
        ana = new User("ana", "ana@alumini.si", "$2a$10$zakodiranoGeslo");
        ana.setId(2L);
        ana.setVloga(Vloga.USER);
        ana.setBlokiran(false);
    }

    // Pomožna metoda: zahteva za urejanje z danimi podatki.
    private UrejanjeUporabnikaRequest zahteva(String ime, String email, Vloga vloga,
                                              boolean blokiran, String razlog) {
        UrejanjeUporabnikaRequest req = new UrejanjeUporabnikaRequest();
        req.setUsername(ime);
        req.setEmail(email);
        req.setVloga(vloga);
        req.setBlokiran(blokiran);
        req.setRazlogBlokade(razlog);
        return req;
    }

    // Test 1 (pozitiven): administrator blokira uporabnika z razlogom in mu popravi ime.
    // Podatki se shranijo (presledki odstranjeni), odgovor je UserDto z novim stanjem.
    @Test
    @DisplayName("Blokada z razlogom shrani spremembe in vrne posodobljen profil")
    void blokadaZRazlogomUspe() {
        when(userDao.findById(2L)).thenReturn(Optional.of(ana));
        when(userDao.save(any(User.class))).thenAnswer(klic -> klic.getArgument(0));

        UserDto rezultat = controller.uredi(2L,
                zahteva("  ana_nova ", "ana@alumini.si", Vloga.USER, true, "  Neprimerne objave "),
                admin);

        assertEquals("ana_nova", rezultat.getUsername());
        assertTrue(rezultat.isBlokiran());
        assertEquals("Neprimerne objave", rezultat.getRazlogBlokade());
        assertEquals("USER", rezultat.getVloga());
        // Geslo se ne spremeni (in ga UserDto sploh nima).
        assertEquals("$2a$10$zakodiranoGeslo", ana.getPassword());
        verify(userDao).save(ana);
    }

    // Test 2 (negativen, PU16 alternativni tok 5b): zadnjemu administratorju
    // vloge ni mogoče odvzeti -> 409, nič se ne shrani.
    @Test
    @DisplayName("Zadnjemu administratorju ni mogoče odvzeti vloge (409)")
    void zadnjiAdministratorObdrziVlogo() {
        User edini = new User("sef", "sef@alumini.si", "geslo");
        edini.setId(1L);
        edini.setVloga(Vloga.ADMIN);
        when(userDao.findById(1L)).thenReturn(Optional.of(edini));
        when(userDao.countByVloga(Vloga.ADMIN)).thenReturn(1L);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.uredi(1L, zahteva("sef", "sef@alumini.si", Vloga.USER, false, null), admin));

        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        assertEquals(Vloga.ADMIN, edini.getVloga());
        verify(userDao, never()).save(any());
    }

    // Test 3 (negativen): e-pošto že uporablja drug uporabnik -> 409, nič se ne shrani.
    @Test
    @DisplayName("Zasedena e-pošta drugega uporabnika vrne 409")
    void zasedenaEposta() {
        when(userDao.findById(2L)).thenReturn(Optional.of(ana));
        when(userDao.existsByEmailIgnoreCaseAndIdNot("bojan@alumini.si", 2L)).thenReturn(true);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.uredi(2L, zahteva("ana", "bojan@alumini.si", Vloga.USER, false, null), admin));

        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        assertEquals("ana@alumini.si", ana.getEmail());
        verify(userDao, never()).save(any());
    }

    // Test 4 (negativen, PU16 alternativni tok 5a): blokada brez razloga je zavrnjena (400).
    // Parametriziran test preveri tri neveljavne razloge: null, prazen niz in same presledke.
    @ParameterizedTest(name = "razlog = \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Blokada brez razloga vrne 400")
    void blokadaBrezRazloga(String razlog) {
        when(userDao.findById(2L)).thenReturn(Optional.of(ana));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.uredi(2L, zahteva("ana", "ana@alumini.si", Vloga.USER, true, razlog), admin));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        assertFalse(ana.jeBlokiran());
        verify(userDao, never()).save(any());
    }

    // Test 5 (negativen): administrator ne more blokirati samega sebe,
    // sicer bi se zaklenil iz aplikacije -> 409.
    @Test
    @DisplayName("Administrator ne more blokirati samega sebe (409)")
    void blokadaSamegaSebe() {
        User jaz = new User("admin", "admin@alumini.si", "geslo");
        jaz.setId(1L);
        jaz.setVloga(Vloga.ADMIN);
        when(userDao.findById(1L)).thenReturn(Optional.of(jaz));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.uredi(1L, zahteva("admin", "admin@alumini.si", Vloga.ADMIN, true, "test"), admin));

        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        verify(userDao, never()).save(any());
    }

    // Test 6 (negativen): urejanje neobstoječega uporabnika vrne 404.
    @Test
    @DisplayName("Urejanje neobstoječega uporabnika vrne 404")
    void neobstojecUporabnik() {
        when(userDao.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.uredi(99L, zahteva("x", "x@alumini.si", Vloga.USER, false, null), admin));

        assertEquals(HttpStatus.NOT_FOUND, napaka.getStatusCode());
        verify(userDao, never()).save(any());
    }
}
