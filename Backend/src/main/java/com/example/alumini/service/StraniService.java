            package com.example.alumini.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.alumini.dao.AlbumSlikeDao;
import com.example.alumini.dao.StranDao;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Stran;

@Service
public class StraniService {

    @Autowired
    private StranDao stranDao;

    @Autowired
    private AlbumSlikeDao albumSlikeDao;

    /**
     * Strani albuma po vrstnem redu. Album brez strani (ustvarjen pred uvedbo strani)
     * dobi prvo stran, nanjo pa se prenesejo vse obstoječe postavitve slik na enakih položajih.
     * Ker lahko piše, ni primerna za @Transactional(readOnly = true).
     */
    @Transactional
    public List<Stran> strani(Albumi album) {
        List<Stran> strani = stranDao.straniAlbuma(album.getId());
        if (!strani.isEmpty()) {
            return strani;
        }
        Stran prva = new Stran();
        prva.setAlbum(album);
        prva.setVrstniRed(0);
        prva = stranDao.save(prva);
        albumSlikeDao.dodeliStran(album.getId(), prva);
        return List.of(prva);
    }

    /** Izbrana stran albuma; brez stranId je to prva stran. Tuja ali neobstoječa stran je 404. */
    @Transactional
    public Stran stran(Albumi album, Integer stranId) {
        List<Stran> strani = strani(album);
        if (stranId == null) {
            return strani.get(0);
        }
        return strani.stream()
                .filter(s -> s.getId().equals(stranId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stran ne obstaja"));
    }
}
