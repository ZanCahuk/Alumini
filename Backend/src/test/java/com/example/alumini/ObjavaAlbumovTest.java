package com.example.alumini.rest;

import com.example.alumini.dao.AlbumSlikeDao;
import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.service.StraniService;
import com.example.alumini.vao.AlbumSlike;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Slike;
import com.example.alumini.vao.Stran;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

/** Unit testi za javni prikaz objavljenih albumov. */
@ExtendWith(MockitoExtension.class)
class ObjavaAlbumovTest {

    @Mock private AlbumiDao albumiDao;
    @Mock private AlbumSlikeDao albumSlikeDao;
    @Mock private StraniService straniService;

    @InjectMocks private JavniAlbumiController controller;

    private Albumi objavljen;

    // Pred vsakim testom pripravimo objavljen album.
    @BeforeEach
    void pripravi() {
        objavljen = new Albumi(1, "Izlet", "Maturantski izlet", "PUBLIC");
        when(albumiDao.findById(1)).thenReturn(Optional.of(objavljen));
    }

    // Test 7: album s statusom PUBLIC je viden v javnem delu.
    @Test
    @DisplayName("Objavljen album je javno dostopen")
    void ogledObjavljenegaAlbuma() {
        Albumi rezultat = controller.album(1);

        assertSame(objavljen, rezultat);
    }

    // Test 10: postavitev objavljenega albuma vrne slike v vrstnem redu iz baze.
    @Test
    @DisplayName("Postavitev objavljenega albuma vrne slike s pravimi podatki")
    void postavitevObjavljenegaAlbuma() {
        Stran stran = new Stran();
        stran.setId(7);
        when(straniService.stran(objavljen, null)).thenReturn(stran);
        when(albumSlikeDao.findByStranIdOrderByZIndex(7))
                .thenReturn(List.of(postavljena(5, 10, 1), postavljena(6, 50, 2)));

        List<PostavitevDto> rezultat = controller.postavitev(1, null);

        assertEquals(List.of(
                new PostavitevDto(5, 10, 20, 300, 200, 0, 1),
                new PostavitevDto(6, 50, 20, 300, 200, 0, 2)), rezultat);
    }

    // Pomožna metoda: slika na platnu z danim ID-jem, položajem x in plastjo.
    private AlbumSlike postavljena(int slikaId, double x, int zIndex) {
        Slike slika = new Slike();
        slika.setId(slikaId);
        AlbumSlike a = new AlbumSlike();
        a.setAlbum(objavljen);
        a.setSlika(slika);
        a.setX(x);
        a.setY(20);
        a.setWidth(300);
        a.setHeight(200);
        a.setZIndex(zIndex);
        return a;
    }
}
