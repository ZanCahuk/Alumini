package com.example.alumini.rest;

import com.example.alumini.dao.AlbumSlikeDao;
import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.PoglavjeDao;
import com.example.alumini.dto.PoglavjeDto;
import com.example.alumini.service.StraniService;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Poglavje;
import com.example.alumini.vao.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit testi za javni ogled strukture albuma (TASK-05, AC-10):
 * poglavja objavljenega albuma vidi vsak, poglavja zasebnega albuma pa javno niso dostopna (404).
 */
@ExtendWith(MockitoExtension.class)
class JavniOgledPoglavijTest {

    @Mock private AlbumiDao albumiDao;
    @Mock private AlbumSlikeDao albumSlikeDao;
    @Mock private PoglavjeDao poglavjeDao;
    @Mock private StraniService straniService;

    @InjectMocks private JavniAlbumiController controller;

    private User ana;

    // Pred vsakim testom: aktivna (neblokirana) lastnica albuma.
    @BeforeEach
    void pripravi() {
        ana = new User("ana", "ana@alumini.si", "geslo");
        ana.setBlokiran(false);
    }

    private Albumi album(String status) {
        Albumi a = new Albumi(1, "Maturantski izlet", "", status);
        a.setLastnik(ana);
        return a;
    }

    // Test 1 (pozitiven): objavljen album vrne poglavja v vrstnem redu iz baze,
    // podpoglavje pa ima pravilno označeno nadrejeno poglavje in datume.
    @Test
    @DisplayName("Objavljen album javno vrne svoja poglavja")
    void poglavjaObjavljenegaAlbuma() {
        Albumi objavljen = album("PUBLIC");
        Poglavje vrhnje = new Poglavje();
        vrhnje.setId(10);
        vrhnje.setAlbum(objavljen);
        vrhnje.setNaslov("Prvi dan");
        vrhnje.setDatumOd(LocalDate.of(2026, 6, 1));
        Poglavje podpoglavje = new Poglavje();
        podpoglavje.setId(11);
        podpoglavje.setAlbum(objavljen);
        podpoglavje.setNadrejeno(vrhnje);
        podpoglavje.setNaslov("Dopoldne");
        when(albumiDao.findById(1)).thenReturn(Optional.of(objavljen));
        when(poglavjeDao.poglavjaAlbuma(1)).thenReturn(List.of(vrhnje, podpoglavje));

        List<PoglavjeDto> rezultat = controller.poglavja(1);

        assertEquals(2, rezultat.size());
        assertEquals("Prvi dan", rezultat.get(0).naslov());
        assertEquals(LocalDate.of(2026, 6, 1), rezultat.get(0).datumOd());
        assertNull(rezultat.get(0).nadrejenoId());
        assertEquals(10, rezultat.get(1).nadrejenoId());
    }

    // Test 2 (negativen, AC-10): poglavja zasebnega albuma javno niso dostopna (404),
    // do poglavij v bazi sploh ne pride.
    @Test
    @DisplayName("Poglavja zasebnega albuma javno vrnejo 404")
    void zasebenAlbum() {
        when(albumiDao.findById(1)).thenReturn(Optional.of(album("PRIVATE")));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.poglavja(1));

        assertEquals(HttpStatus.NOT_FOUND, napaka.getStatusCode());
        verifyNoInteractions(poglavjeDao);
    }

    // Test 3 (negativen, PU16): objavljen album blokiranega lastnika javno ni viden, tudi njegova poglavja ne.
    @Test
    @DisplayName("Poglavja albuma blokiranega lastnika javno vrnejo 404")
    void blokiranLastnik() {
        ana.setBlokiran(true);
        when(albumiDao.findById(1)).thenReturn(Optional.of(album("PUBLIC")));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> controller.poglavja(1));

        assertEquals(HttpStatus.NOT_FOUND, napaka.getStatusCode());
        verifyNoInteractions(poglavjeDao);
    }
}
