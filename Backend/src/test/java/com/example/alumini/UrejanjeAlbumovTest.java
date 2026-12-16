package com.example.alumini.rest;

import com.example.alumini.dao.AlbumSlikeDao;
import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.SlikeDao;
import com.example.alumini.dao.UserDao;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/** Unit testi za urejanje albumov. Baza je nadomeščena z Mockito mocki. */
@ExtendWith(MockitoExtension.class)
class UrejanjeAlbumovTest {

    @Mock private AlbumiDao albumiDao;
    @Mock private UserDao userDao;
    @Mock private AlbumSlikeDao albumSlikeDao;
    @Mock private SlikeDao slikeDao;

    @InjectMocks private AlbumiController albumiController;
    @InjectMocks private AlbumSlikeController albumSlikeController;

    private User lastnik;
    private Albumi album;

    // Urejanje je dovoljeno lastniku ali administratorju; testi tečejo kot administrator.
    private final Authentication admin = new TestingAuthenticationToken("admin", null, "ROLE_ADMIN");

    // Pred vsakim testom pripravimo svež album z lastnikom.
    @BeforeEach
    void pripravi() {
        lastnik = new User();
        album = new Albumi(1, "Staro ime", "Star opis", "PRIVATE");
        album.setLastnik(lastnik);
    }

    // Test 1 (pozitiven): urejanje shrani nove podatke, ID vzame iz poti,
    // lastnik ostane isti.
    @Test
    @DisplayName("Urejanje albuma shrani spremembe ter ohrani ID in lastnika")
    void urejanjeObstojecegaAlbuma() {
        when(albumiDao.findById(1)).thenReturn(Optional.of(album));
        when(albumiDao.save(any(Albumi.class))).thenAnswer(klic -> klic.getArgument(0));
        // Zahtevek namenoma nosi napačen ID in nima lastnika.
        Albumi sprememba = new Albumi(99, "Novo ime", "Nov opis", "PRIVATE");

        Albumi rezultat = albumiController.updateAlbumi(1, sprememba, admin);

        assertEquals(1, rezultat.getId());
        assertEquals("Novo ime", rezultat.getName());
        assertEquals("Nov opis", rezultat.getDescription());
        assertSame(lastnik, rezultat.getLastnik());
        verify(albumiDao).save(sprememba);
    }

    // Test 4 (negativen): album ne obstaja -> 404, stara postavitev se ne izbriše
    // in nič se ne shrani.
    @Test
    @DisplayName("Shranjevanje postavitve za neobstoječ album vrne 404 in ničesar ne spremeni")
    void postavitevZaNeobstojecAlbum() {
        when(albumiDao.findById(99)).thenReturn(Optional.empty());
        List<PostavitevDto> postavitev = List.of(new PostavitevDto(5, 10, 20, 300, 200, 0, 1));

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> albumSlikeController.shraniPostavitev(99, null,  postavitev, admin));

        assertEquals(HttpStatus.NOT_FOUND, napaka.getStatusCode());
        verify(albumSlikeDao, never()).deleteByAlbumId(anyInt());
        verify(albumSlikeDao, never()).saveAll(anyList());
    }
}