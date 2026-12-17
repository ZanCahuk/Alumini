package com.example.alumini.rest;

import com.example.alumini.dao.AlbumSlikeDao;
import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.SlikeDao;
import com.example.alumini.service.StraniService;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Stran;
import com.example.alumini.vao.Slike;
import com.example.alumini.vao.User;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/** Unit testi: slike in albume vidi samo lastnik (ali administrator). */
@ExtendWith(MockitoExtension.class)
class LastnistvoTest {

    @Mock private AlbumiDao albumiDao;
    @Mock private AlbumSlikeDao albumSlikeDao;
    @Mock private SlikeDao slikeDao;
    @Mock private StraniService straniService;

    @InjectMocks private AlbumiController albumiController;
    @InjectMocks private AlbumSlikeController albumSlikeController;
    @InjectMocks private SlikeController slikeController;

    private final Authentication ana = new TestingAuthenticationToken("ana", null, "ROLE_USER");

    @Test
    @DisplayName("Tujega albuma ni mogoče odpreti")
    void tujAlbum() {
        when(albumiDao.findById(1)).thenReturn(Optional.of(album("bor")));

        assertStatus(HttpStatus.FORBIDDEN, () -> albumiController.getAlbumi(1, ana));
    }

    @Test
    @DisplayName("Tuje slike ni mogoče izbrisati")
    void brisanjeTujeSlike() {
        when(slikeDao.findById(5)).thenReturn(Optional.of(slika("bor")));

        assertStatus(HttpStatus.FORBIDDEN, () -> slikeController.deleteSlika(5, ana));
        verify(slikeDao, never()).deleteById(anyInt());
    }

    @Test
    @DisplayName("Tuje slike ni mogoče dodati v svoj album")
    void tujaSlikaVAlbumu() {
        when(albumiDao.findById(1)).thenReturn(Optional.of(album("ana")));
        when(slikeDao.findById(5)).thenReturn(Optional.of(slika("bor")));
        Stran stran = new Stran();
        stran.setId(7);
        when(straniService.stran(any(), any())).thenReturn(stran);

        assertStatus(HttpStatus.FORBIDDEN, () -> albumSlikeController.shraniPostavitev(
                1,null,  List.of(new PostavitevDto(5, 0, 0, 100, 100, 0, 0)), ana));
        verify(albumSlikeDao, never()).saveAll(anyList());
    }

    @Test
    @DisplayName("Neprijavljen uporabnik ne dobi seznama slik")
    void gostBrezSlik() {
        assertStatus(HttpStatus.UNAUTHORIZED, () -> slikeController.getSlike(null));
        verifyNoInteractions(slikeDao);
    }

    private void assertStatus(HttpStatus status, org.junit.jupiter.api.function.Executable klic) {
        assertEquals(status, assertThrows(ResponseStatusException.class, klic).getStatusCode());
    }

    private User uporabnik(String ime) {
        return new User(ime, ime + "@example.com", "x");
    }

    private Albumi album(String lastnik) {
        Albumi a = new Albumi(1, "Album", "", "PRIVATE");
        a.setLastnik(uporabnik(lastnik));
        return a;
    }

    private Slike slika(String lastnik) {
        Slike s = new Slike();
        s.setId(5);
        s.setLastnik(uporabnik(lastnik));
        return s;
    }
}
