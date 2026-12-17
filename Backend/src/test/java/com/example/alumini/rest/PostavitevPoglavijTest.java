package com.example.alumini.rest;

import com.example.alumini.dao.AlbumSlikeDao;
import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.SlikeDao;
import com.example.alumini.service.StraniService;
import com.example.alumini.vao.AlbumSlike;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Slike;
import com.example.alumini.vao.Stran;
import com.example.alumini.vao.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit testi za AC-06: shranjevanje postavitve enega dela albuma ne spremeni ostalih.
 * Po TASK-02/TASK-07 so slike vezane na stran albuma (AlbumSlike.stran), poglavje pa se začne
 * na določeni strani. Postavitev poglavja je torej postavitev njegovih strani.
 */
@ExtendWith(MockitoExtension.class)
class PostavitevPoglavijTest {

    @Mock private AlbumSlikeDao albumSlikeDao;
    @Mock private AlbumiDao albumiDao;
    @Mock private SlikeDao slikeDao;
    @Mock private StraniService straniService;

    @InjectMocks private AlbumSlikeController controller;

    // Zajame seznam, ki ga kontroler pošlje v saveAll, da preverimo, na katero stran se shrani.
    @Captor private ArgumentCaptor<List<AlbumSlike>> shranjene;

    private final Authentication ana = new TestingAuthenticationToken("ana", null, "ROLE_USER");

    private User lastnica;
    private Albumi album;
    private Stran stranPoglavja;

    // Pred vsakim testom: album z ID 1 lastnice "ana" in stran 8, na kateri se začne poglavje.
    @BeforeEach
    void pripravi() {
        lastnica = new User("ana", "ana@alumini.si", "geslo");
        album = new Albumi(1, "Maturantski izlet", "", "PRIVATE");
        album.setLastnik(lastnica);
        stranPoglavja = new Stran();
        stranPoglavja.setId(8);
        stranPoglavja.setAlbum(album);
        when(albumiDao.findById(1)).thenReturn(Optional.of(album));
        when(straniService.stran(album, 8)).thenReturn(stranPoglavja);
    }

    private Slike slika(int id) {
        Slike s = new Slike();
        s.setId(id);
        s.setLastnik(lastnica);
        return s;
    }

    // Test 1 (pozitiven, AC-06): shranjevanje izbriše in na novo zapiše samo postavitev izbrane strani.
    // Postavitve drugih strani (drugih poglavij) se ne izbrišejo, ker se deleteByAlbumId ne pokliče.
    @Test
    @DisplayName("AC-06: shranjevanje spremeni samo postavitev izbrane strani")
    void shraniSamoIzbranoStran() {
        when(slikeDao.findById(5)).thenReturn(Optional.of(slika(5)));
        when(albumSlikeDao.saveAll(anyList())).thenAnswer(klic -> klic.getArgument(0));

        List<PostavitevDto> rezultat = controller.shraniPostavitev(
                1, 8, List.of(new PostavitevDto(5, 40, 60, 300, 200, 0, 1)), ana);

        verify(albumSlikeDao).deleteByStranId(8);
        verify(albumSlikeDao, never()).deleteByAlbumId(anyInt());
        verify(albumSlikeDao).saveAll(shranjene.capture());
        assertEquals(1, shranjene.getValue().size());
        assertSame(stranPoglavja, shranjene.getValue().get(0).getStran());
        assertEquals(40, rezultat.get(0).x());
    }

    // Test 2 (pozitiven, AC-06): branje postavitve vrne samo slike izbrane strani,
    // ne slik celotnega albuma.
    @Test
    @DisplayName("AC-06: branje vrne samo postavitev izbrane strani")
    void beriSamoIzbranoStran() {
        AlbumSlike naStrani = new AlbumSlike();
        naStrani.setAlbum(album);
        naStrani.setStran(stranPoglavja);
        naStrani.setSlika(slika(5));
        naStrani.setX(40);
        when(albumSlikeDao.findByStranIdOrderByZIndex(8)).thenReturn(List.of(naStrani));

        List<PostavitevDto> rezultat = controller.getPostavitev(1, 8, ana);

        assertEquals(List.of(PostavitevDto.from(naStrani)), rezultat);
        verify(albumSlikeDao, never()).findByAlbumIdOrderByZIndex(anyInt());
    }
}
