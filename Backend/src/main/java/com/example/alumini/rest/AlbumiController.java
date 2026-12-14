package com.example.alumini.rest;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;

import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.UserDao;
import com.example.alumini.security.Pravice;
import com.example.alumini.vao.Albumi;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.example.alumini.vao.User;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
public class AlbumiController {

    @Autowired
    private AlbumiDao dao;

    @Autowired
    private UserDao userDao;

    @PostMapping("/albumi")
        public void addAlbumi(@RequestBody Albumi a, Authentication authentication) {
        if (authentication == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Za ustvarjanje albuma se moraš prijaviti");
        }
        User lastnik = userDao.findByUsername(authentication.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Uporabnik ne obstaja"));
        a.setId(null); // sicer bi POST z obstoječim id-jem prepisal tuj album
        a.setLastnik(lastnik);
        dao.save(a);
    }

    // @PostMapping("/albumi/bulk")
    // public Iterable<Albumi> addMoreAlbumi(@RequestBody List<Albumi> albumi) {
    //     return dao.saveAll(albumi);
    // }

    @GetMapping("/albumi")
    public Iterable<Albumi> getAlbumi(Authentication authentication) {
        return dao.albumiLastnika(Pravice.zahtevajPrijavo(authentication));
    }

    @GetMapping("/albumi/{id}")
    public Albumi getAlbumi(@PathVariable("id") Integer id, Authentication authentication) {
        Albumi album = dao.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album ne obstaja"));
        Pravice.preveriUrejanjeAlbuma(album, authentication);
        return album;
    }

@GetMapping("/albumi/iskanje")
public PagedModel<Albumi> iskanje(
        @RequestParam(defaultValue = "") String q,
        @PageableDefault(size = 5, sort = "id") Pageable pageable,
        Authentication authentication) {

    return new PagedModel<>(
            dao.iskanjeLastnika(Pravice.zahtevajPrijavo(authentication), q, pageable));
}

    @PutMapping("/albumi/{id}")
    public Albumi updateAlbumi(@PathVariable("id") Integer id,
                               @RequestBody Albumi a,
                               Authentication authentication) {
        Albumi obstojec = dao.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album ne obstaja"));
        Pravice.preveriUrejanjeAlbuma(obstojec, authentication);
        a.setId(id);
        a.setLastnik(obstojec.getLastnik());
        return dao.save(a);
    }

    @DeleteMapping("/albumi/{id}")
    public void deleteAlbumi(@PathVariable Integer id, Authentication authentication) {
        Albumi obstojec = dao.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album ne obstaja"));
        Pravice.preveriUrejanjeAlbuma(obstojec, authentication);
        dao.delete(obstojec);
    }

    // Izbriše albume vseh uporabnikov: v SecurityConfig dovoljeno samo administratorju.
    @DeleteMapping("/albumi")
    public void deleteAllAlbumi() {
        dao.deleteAll();
    }
}