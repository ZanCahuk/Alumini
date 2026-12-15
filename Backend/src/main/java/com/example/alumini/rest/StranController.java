package com.example.alumini.rest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.alumini.dao.AlbumSlikeDao;
import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.PoglavjeDao;
import com.example.alumini.dao.StranDao;
import com.example.alumini.dto.StranDto;
import com.example.alumini.dto.StranRequest;
import com.example.alumini.security.Pravice;
import com.example.alumini.service.StraniService;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Poglavje;
import com.example.alumini.vao.Stran;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/albumi/{id}/strani")
public class StranController {

    @Autowired
    private StranDao dao;

    @Autowired
    private AlbumiDao albumiDao;

    @Autowired
    private AlbumSlikeDao albumSlikeDao;

    @Autowired
    private PoglavjeDao poglavjeDao;

    @Autowired
    private StraniService straniService;

    @GetMapping
    @Transactional
    public List<StranDto> seznam(@PathVariable("id") Integer albumId, Authentication authentication) {
        Albumi album = dostopniAlbum(albumId, authentication);
        return straniService.strani(album).stream().map(StranDto::iz).toList();
    }

    // Nova stran se doda na konec albuma.
    @PostMapping
    @Transactional
    public ResponseEntity<StranDto> dodaj(@PathVariable("id") Integer albumId, Authentication authentication) {
        Albumi album = dostopniAlbum(albumId, authentication);
        List<Stran> strani = straniService.strani(album);

        Stran nova = new Stran();
        nova.setAlbum(album);
        nova.setVrstniRed(strani.get(strani.size() - 1).getVrstniRed() + 1);
        return ResponseEntity.status(HttpStatus.CREATED).body(StranDto.iz(dao.save(nova)));
    }

    // Nastavi poglavje, ki se začne na tej strani (null ga odstrani).
    // Vsako poglavje se začne na največ eni strani: če je že drugje, se premakne sem.
    @PutMapping("/{stranId}")
    @Transactional
    public StranDto uredi(@PathVariable("id") Integer albumId,
                          @PathVariable("stranId") Integer stranId,
                          @RequestBody StranRequest req,
                          Authentication authentication) {
        Albumi album = dostopniAlbum(albumId, authentication);
        List<Stran> strani = straniService.strani(album);
        Stran stran = najdi(strani, stranId);

        Poglavje poglavje = null;
        if (req.poglavjeId() != null) {
            poglavje = poglavjeDao.findById(req.poglavjeId())
                    .filter(p -> p.getAlbum().getId().equals(albumId))
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Poglavje ne obstaja v tem albumu"));
            for (Stran druga : strani) {
                if (!druga.getId().equals(stranId) && druga.getPoglavje() != null
                        && druga.getPoglavje().getId().equals(poglavje.getId())) {
                    druga.setPoglavje(null);
                    dao.save(druga);
                }
            }
        }
        stran.setPoglavje(poglavje);
        return StranDto.iz(dao.save(stran));
    }

    // Nov vrstni red strani: seznam ID-jev vseh strani albuma.
    @PutMapping("/vrstni-red")
    @Transactional
    public List<StranDto> vrstniRed(@PathVariable("id") Integer albumId,
                                    @RequestBody List<Integer> idji,
                                    Authentication authentication) {
        Albumi album = dostopniAlbum(albumId, authentication);
        List<Stran> strani = straniService.strani(album);

        if (idji.size() != strani.size()
                || !new HashSet<>(idji).equals(new HashSet<>(strani.stream().map(Stran::getId).toList()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seznam mora vsebovati vse strani albuma");
        }
        for (int i = 0; i < idji.size(); i++) {
            Stran s = najdi(strani, idji.get(i));
            s.setVrstniRed(i);
            dao.save(s);
        }
        return dao.straniAlbuma(albumId).stream().map(StranDto::iz).toList();
    }

    // Izbriše stran in postavitve slik na njej (same slike ostanejo). Zadnje strani ni mogoče izbrisati.
    @DeleteMapping("/{stranId}")
    @Transactional
    public ResponseEntity<Void> izbrisi(@PathVariable("id") Integer albumId,
                                        @PathVariable("stranId") Integer stranId,
                                        Authentication authentication) {
        Albumi album = dostopniAlbum(albumId, authentication);
        List<Stran> strani = new ArrayList<>(straniService.strani(album));
        Stran stran = najdi(strani, stranId);
        if (strani.size() == 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Album mora imeti vsaj eno stran");
        }

        albumSlikeDao.deleteByStranId(stranId);
        dao.delete(stran);
        strani.remove(stran);
        for (int i = 0; i < strani.size(); i++) {
            strani.get(i).setVrstniRed(i);
            dao.save(strani.get(i));
        }
        return ResponseEntity.noContent().build();
    }

    private Stran najdi(List<Stran> strani, Integer stranId) {
        return strani.stream()
                .filter(s -> s.getId().equals(stranId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stran ne obstaja"));
    }

    private Albumi dostopniAlbum(Integer id, Authentication authentication) {
        Albumi album = albumiDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album ne obstaja"));
        Pravice.preveriUrejanjeAlbuma(album, authentication);
        return album;
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> napaka(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode())
                .body(Map.of("message", e.getReason() == null ? "Napaka" : e.getReason()));
    }
}
