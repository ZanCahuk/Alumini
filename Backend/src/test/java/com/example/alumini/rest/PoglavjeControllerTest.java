package com.example.alumini.rest;

import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.PoglavjeDao;
import com.example.alumini.dto.PoglavjeDto;
import com.example.alumini.dto.PoglavjeRequest;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Poglavje;
import com.example.alumini.vao.User;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit testi za poglavja albuma (US-07, sprejemni kriteriji AC-01, AC-02, AC-03, AC-05, AC-10).
 * Baza je nadomeščena z Mockito mocki. Naslov preverja Bean Validation (@NotBlank, @Size)
 * na PoglavjeRequest, zato ga testiramo z validatorjem, kot ga uporabi Spring ob @Valid.
 */
@ExtendWith(MockitoExtension.class)
class PoglavjeControllerTest {

    private static ValidatorFactory tovarna;
    private static Validator validator;

    @Mock private PoglavjeDao poglavjeDao;
    @Mock private AlbumiDao albumiDao;

    @InjectMocks private PoglavjeController controller;

    // Lastnica albuma; vsi testi razen testa tujega albuma tečejo kot ona.
    private final Authentication ana = new TestingAuthenticationToken("ana", null, "ROLE_USER");

    private Albumi album;

    // Validator je drag za ustvarjanje, zato ga naredimo enkrat za ves razred.
    @BeforeAll
    static void ustvariValidator() {
        tovarna = Validation.buildDefaultValidatorFactory();
        validator = tovarna.getValidator();
    }

    @AfterAll
    static void zapriValidator() {
        tovarna.close();
    }

    // Pred vsakim testom: album z ID 1, katerega lastnica je "ana".
    @BeforeEach
    void pripravi() {
        album = new Albumi(1, "Maturantski izlet", "", "PRIVATE");
        album.setLastnik(new User("ana", "ana@alumini.si", "geslo"));
    }

    // Pomožne metode za pripravo podatkov.
    private static PoglavjeRequest zahteva(Integer nadrejenoId, String naslov, LocalDate od, LocalDate doo) {
        return new PoglavjeRequest(nadrejenoId, naslov, null, od, doo, null);
    }

    private Poglavje poglavje(int id, Poglavje nadrejeno, int vrstniRed) {
        Poglavje p = new Poglavje();
        p.setId(id);
        p.setAlbum(album);
        p.setNadrejeno(nadrejeno);
        p.setNaslov("Poglavje " + id);
        p.setVrstniRed(vrstniRed);
        return p;
    }

    private static Set<ConstraintViolation<PoglavjeRequest>> napakeNaslova(String naslov) {
        return validator.validateProperty(zahteva(null, naslov, null, null), "naslov");
    }

    // Test 1 (pozitiven, AC-01): novo poglavje se shrani na konec seznama, naslov brez presledkov.
    @Test
    @DisplayName("AC-01: novo poglavje se shrani na konec seznama")
    void dodajPoglavjeNaKonec() {
        when(albumiDao.findById(1)).thenReturn(Optional.of(album));
        when(poglavjeDao.poglavjaAlbuma(1)).thenReturn(List.of(poglavje(10, null, 0)));
        when(poglavjeDao.save(any(Poglavje.class))).thenAnswer(klic -> klic.getArgument(0));

        ResponseEntity<PoglavjeDto> odgovor = controller.dodaj(1, zahteva(null, "  Prvi dan  ", null, null), ana);

        assertEquals(HttpStatus.CREATED, odgovor.getStatusCode());
        assertEquals("Prvi dan", odgovor.getBody().naslov());
        assertEquals(1, odgovor.getBody().vrstniRed());
        assertNull(odgovor.getBody().nadrejenoId());
    }

    // Test 2 (negativen, AC-02): prazen naslov, sami presledki in naslov, daljši od 100 znakov,
    // so neveljavni (Spring zato vrne 400 in kontroler se sploh ne pokliče).
    @ParameterizedTest(name = "naslov dolžine {0}")
    @NullAndEmptySource
    @MethodSource("neveljavniNaslovi")
    @DisplayName("AC-02: neveljaven naslov je zavrnjen")
    void neveljavenNaslov(String naslov) {
        assertFalse(napakeNaslova(naslov).isEmpty());
    }

    static Stream<String> neveljavniNaslovi() {
        return Stream.of("   ", "a".repeat(101), "a".repeat(150));
    }

    // Test 3 (pozitiven, AC-02 meja): naslov z natanko 100 znaki je še veljaven.
    @Test
    @DisplayName("AC-02: naslov s 100 znaki je veljaven")
    void naslovNaMeji() {
        assertTrue(napakeNaslova("a".repeat(100)).isEmpty());
    }

    // Test 4 (negativen, AC-05): končni datum pred začetnim vrne 400, nič se ne shrani.
    @Test
    @DisplayName("AC-05: končni datum pred začetnim vrne 400")
    void datumDoPredDatumOd() {
        when(albumiDao.findById(1)).thenReturn(Optional.of(album));
        PoglavjeRequest req = zahteva(null, "Poletje", LocalDate.of(2026, 7, 10), LocalDate.of(2026, 7, 1));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.dodaj(1, req, ana));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        verify(poglavjeDao, never()).save(any());
    }

    // Test 5 (pozitiven, AC-03): podpoglavje (druga raven) je dovoljeno.
    @Test
    @DisplayName("AC-03: poglavju je mogoče dodati podpoglavje")
    void podpoglavjeJeDovoljeno() {
        Poglavje vrhnje = poglavje(10, null, 0);
        when(albumiDao.findById(1)).thenReturn(Optional.of(album));
        when(poglavjeDao.poglavjaAlbuma(1)).thenReturn(List.of(vrhnje));
        when(poglavjeDao.save(any(Poglavje.class))).thenAnswer(klic -> klic.getArgument(0));

        ResponseEntity<PoglavjeDto> odgovor = controller.dodaj(1, zahteva(10, "Dopoldne", null, null), ana);

        assertEquals(10, odgovor.getBody().nadrejenoId());
    }

    // Test 6 (negativen, AC-03): podpoglavju ni mogoče dodati tretje ravni -> 400, nič se ne shrani.
    @Test
    @DisplayName("AC-03: tretja raven poglavij vrne 400")
    void tretjaRavenZavrnjena() {
        Poglavje vrhnje = poglavje(10, null, 0);
        Poglavje podpoglavje = poglavje(11, vrhnje, 0);
        when(albumiDao.findById(1)).thenReturn(Optional.of(album));
        when(poglavjeDao.poglavjaAlbuma(1)).thenReturn(List.of(vrhnje, podpoglavje));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.dodaj(1, zahteva(11, "Tretja raven", null, null), ana));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        verify(poglavjeDao, never()).save(any());
    }

    // Test 7 (negativen, AC-10): uporabnik B ne sme dodati poglavja v album uporabnika A -> 403.
    // Do poglavij v bazi sploh ne pride.
    @Test
    @DisplayName("AC-10: poglavja v tujem albumu ni mogoče dodati (403)")
    void tujAlbum() {
        when(albumiDao.findById(1)).thenReturn(Optional.of(album));
        Authentication bor = new TestingAuthenticationToken("bor", null, "ROLE_USER");

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.dodaj(1, zahteva(null, "Vsiljeno", null, null), bor));

        assertEquals(HttpStatus.FORBIDDEN, napaka.getStatusCode());
        verifyNoInteractions(poglavjeDao);
    }
}
