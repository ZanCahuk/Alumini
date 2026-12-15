package com.example.alumini.rest;

import com.example.alumini.dao.AlbumSlikeDao;
import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.PoglavjeDao;
import com.example.alumini.dao.SlikeDao;
import com.example.alumini.security.Pravice;
import com.example.alumini.vao.AlbumSlike;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Poglavje;
import com.example.alumini.vao.Slike;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
public class AlbumSlikeController {

    @Autowired
    private AlbumSlikeDao dao;

    @Autowired
    private AlbumiDao albumiDao;

    @Autowired
    private SlikeDao slikeDao;

    @Autowired
    private PoglavjeDao poglavjeDao;

    @GetMapping("/albumi/{id}/slike")
    public List<PostavitevDto> getPostavitev(@PathVariable("id") Integer id,
                                             @RequestParam(value = "poglavjeId", required = false) Integer poglavjeId,
                                             Authentication authentication) {
        dostopniAlbum(id, authentication);
        preveriPoglavje(id, poglavjeId);
        return postavitevPoglavja(id, poglavjeId).stream()
                .map(PostavitevDto::from)
                .toList();
    }

    // Slike za urejevalnik: slike lastnika albuma (tudi ko ureja administrator)
    // in slike, ki so v albumu že od prej, da se ob shranjevanju ne izgubijo.
    @GetMapping("/albumi/{id}/razpolozljive-slike")
    public List<Slike> razpolozljiveSlike(@PathVariable("id") Integer id, Authentication authentication) {
        Albumi album = dostopniAlbum(id, authentication);
        String lastnik = album.getLastnikUsername() != null ? album.getLastnikUsername() : authentication.getName();

        Map<Integer, Slike> slike = new LinkedHashMap<>();
        slikeDao.slikeLastnika(lastnik).forEach(s -> slike.put(s.getId(), s));
        dao.findByAlbumIdOrderByZIndex(id).forEach(a ->
                // getSlika() je lazy proxy, ki ga Jackson ne zna serializirati.
                slike.putIfAbsent(a.getSlika().getId(), Hibernate.unproxy(a.getSlika(), Slike.class)));
        return List.copyOf(slike.values());
    }

    // Zamenja postavitev izbranega poglavja (brez poglavjeId: »Uvod«) s seznamom, ki ga pošlje urejevalnik.
    // Postavitve drugih poglavij ostanejo nespremenjene.
    @PutMapping("/albumi/{id}/slike")
    @Transactional
    public List<PostavitevDto> shraniPostavitev(@PathVariable("id") Integer id,
                                                @RequestParam(value = "poglavjeId", required = false) Integer poglavjeId,
                                                @RequestBody List<PostavitevDto> postavitev,
                                                Authentication authentication) {
        Albumi album = dostopniAlbum(id, authentication);
        Poglavje poglavje = preveriPoglavje(id, poglavjeId);

        // Preberemo pred brisanjem: slike, ki so v albumu (v katerem koli poglavju) že od prej, smejo ostati.
        Set<Integer> zeVAlbumu = dao.findByAlbumIdOrderByZIndex(id).stream()
                .map(a -> a.getSlika().getId())
                .collect(Collectors.toSet());

        if (poglavje == null) {
            dao.deleteUvodByAlbumId(id);
        } else {
            dao.deleteByAlbumIdAndPoglavjeId(id, poglavje.getId());
        }

        List<AlbumSlike> nove = postavitev.stream().map(p -> {
            Slike slika = slikeDao.findById(p.slikaId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Slika ne obstaja"));
            // Tuje slike ni dovoljeno dodati (sicer bi jo lahko kdo objavil).
            String lastnikAlbuma = album.getLastnikUsername();
            if (lastnikAlbuma != null && !zeVAlbumu.contains(p.slikaId())
                    && !lastnikAlbuma.equals(slika.getLastnikUsername())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Slika ne pripada lastniku albuma");
            }
            AlbumSlike a = new AlbumSlike();
            a.setAlbum(album);
            a.setPoglavje(poglavje);
            a.setSlika(slika);
            a.setX(p.x());
            a.setY(p.y());
            a.setWidth(p.width());
            a.setHeight(p.height());
            a.setRotation(p.rotation());
            a.setZIndex(p.zIndex());
            return a;
        }).toList();

        return dao.saveAll(nove).stream().map(PostavitevDto::from).toList();
    }

    private List<AlbumSlike> postavitevPoglavja(Integer albumId, Integer poglavjeId) {
        return poglavjeId == null
                ? dao.findUvodByAlbumId(albumId)
                : dao.findByAlbumIdAndPoglavjeId(albumId, poglavjeId);
    }

    // null = »Uvod«. Poglavje mora obstajati in pripadati istemu albumu.
    private Poglavje preveriPoglavje(Integer albumId, Integer poglavjeId) {
        if (poglavjeId == null) {
            return null;
        }
        Poglavje poglavje = poglavjeDao.findById(poglavjeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Poglavje ne obstaja"));
        if (!poglavje.getAlbum().getId().equals(albumId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Poglavje ne pripada albumu");
        }
        return poglavje;
    }

    private Albumi dostopniAlbum(Integer id, Authentication authentication) {
        Albumi album = albumiDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album ne obstaja"));
        Pravice.preveriUrejanjeAlbuma(album, authentication);
        return album;
    }
}