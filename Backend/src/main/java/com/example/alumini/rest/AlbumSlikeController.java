package com.example.alumini.rest;

import com.example.alumini.dao.AlbumSlikeDao;
import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.SlikeDao;
import com.example.alumini.security.Pravice;
import com.example.alumini.service.StraniService;
import com.example.alumini.vao.AlbumSlike;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Stran;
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
    private StraniService straniService;

    @GetMapping("/albumi/{id}/slike")
    @Transactional
    public List<PostavitevDto> getPostavitev(@PathVariable("id") Integer id,
                                             @RequestParam(value = "stranId", required = false) Integer stranId,
                                             Authentication authentication) {
        Albumi album = dostopniAlbum(id, authentication);
        Stran stran = straniService.stran(album, stranId);
        return dao.findByStranIdOrderByZIndex(stran.getId()).stream()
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

    // Zamenja postavitev ene strani (brez stranId: prve strani) s seznamom, ki ga pošlje urejevalnik.
    // Postavitve drugih strani ostanejo nespremenjene.
    @PutMapping("/albumi/{id}/slike")
    @Transactional
    public List<PostavitevDto> shraniPostavitev(@PathVariable("id") Integer id,
                                                @RequestParam(value = "stranId", required = false) Integer stranId,
                                                @RequestBody List<PostavitevDto> postavitev,
                                                Authentication authentication) {
        Albumi album = dostopniAlbum(id, authentication);
        Stran stran = straniService.stran(album, stranId);

        // Preberemo pred brisanjem: slike, ki so v albumu (na kateri koli strani) že od prej, smejo ostati.
        Set<Integer> zeVAlbumu = dao.findByAlbumIdOrderByZIndex(id).stream()
                .map(a -> a.getSlika().getId())
                .collect(Collectors.toSet());

        dao.deleteByStranId(stran.getId());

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
            a.setStran(stran);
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

    private Albumi dostopniAlbum(Integer id, Authentication authentication) {
        Albumi album = albumiDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album ne obstaja"));
        Pravice.preveriUrejanjeAlbuma(album, authentication);
        return album;
    }
}