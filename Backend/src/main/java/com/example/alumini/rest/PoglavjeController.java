package com.example.alumini.rest;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.PoglavjeDao;
import com.example.alumini.dto.PoglavjeDto;
import com.example.alumini.dto.PoglavjeRequest;
import com.example.alumini.security.Pravice;
import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Poglavje;

import jakarta.validation.Valid;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/albumi/{id}/poglavja")
public class PoglavjeController {

    
    private static final int NAJVECJA_GLOBINA = 2; //poglavje lahko ima eno podpoglavje

    @Autowired
    private PoglavjeDao dao;

    @Autowired
    private AlbumiDao albumiDao;

    @GetMapping
    @Transactional(readOnly = true)
    public List<PoglavjeDto> seznam(@PathVariable("id") Integer albumId, Authentication authentication) {
        dostopniAlbum(albumId, authentication);
        return dao.poglavjaAlbuma(albumId).stream().map(PoglavjeDto::iz).toList();
    }

    @PostMapping
    @Transactional
    public ResponseEntity<PoglavjeDto> dodaj(@PathVariable("id") Integer albumId,
                                             @Valid @RequestBody PoglavjeRequest req,
                                             Authentication authentication) {
        Albumi album = dostopniAlbum(albumId, authentication);

        Poglavje p = new Poglavje();
        p.setAlbum(album);
        nastavi(p, req, dao.poglavjaAlbuma(albumId));

        return ResponseEntity.status(HttpStatus.CREATED).body(PoglavjeDto.iz(dao.save(p)));
    }

    @PutMapping("/{poglavjeId}")
    @Transactional
    public PoglavjeDto uredi(@PathVariable("id") Integer albumId,
                             @PathVariable("poglavjeId") Integer poglavjeId,
                             @Valid @RequestBody PoglavjeRequest req,
                             Authentication authentication) {
        dostopniAlbum(albumId, authentication);

        List<Poglavje> vsa = dao.poglavjaAlbuma(albumId);
        Poglavje p = najdi(vsa, poglavjeId);
        nastavi(p, req, vsa);

        return PoglavjeDto.iz(dao.save(p));
    }

    //podpoglavja izbrisanega poglavja se ne izbrišejo, ampak se premaknejo nivo višje.
    @DeleteMapping("/{poglavjeId}")
    @Transactional
    public ResponseEntity<Void> izbrisi(@PathVariable("id") Integer albumId,
                                        @PathVariable("poglavjeId") Integer poglavjeId,
                                        Authentication authentication) {
        dostopniAlbum(albumId, authentication);

        List<Poglavje> vsa = dao.poglavjaAlbuma(albumId);
        Poglavje p = najdi(vsa, poglavjeId);

        int vrstniRed = naslednjiVrstniRed(vsa, idNadrejenega(p));
        for (Poglavje otrok : vsa) {
            if (Objects.equals(idNadrejenega(otrok), poglavjeId)) {
                otrok.setNadrejeno(p.getNadrejeno());
                otrok.setVrstniRed(vrstniRed++);
            }
        }
        dao.delete(p);

        return ResponseEntity.noContent().build();
    }

    private void nastavi(Poglavje p, PoglavjeRequest req, List<Poglavje> vsa) {
        if (req.datumOd() != null && req.datumDo() != null && req.datumDo().isBefore(req.datumOd()))
            throw zahtevekNapacen("Datum do ne sme biti pred datumom od");

        Poglavje nadrejeno = null;
        if (req.nadrejenoId() != null) {
            nadrejeno = vsa.stream()
                    .filter(x -> x.getId().equals(req.nadrejenoId()))
                    .findFirst()
                    .orElseThrow(() -> zahtevekNapacen("Nadrejeno poglavje ne obstaja v tem albumu"));
        }

        int raven = 1;
        for (Poglavje x = nadrejeno; x != null; x = x.getNadrejeno()) {
            if (Objects.equals(x.getId(), p.getId()))
                throw zahtevekNapacen("Poglavje ne more biti podrejeno sebi ali svojemu podpoglavju");
            raven++;
        }
        if (raven + nivojiPod(p.getId(), vsa) > NAJVECJA_GLOBINA)
            throw zahtevekNapacen("Dovoljena sta največ " + NAJVECJA_GLOBINA + " nivoja poglavij");

        boolean novoMesto = p.getId() == null || !Objects.equals(idNadrejenega(p), req.nadrejenoId());
        if (req.vrstniRed() != null)
            p.setVrstniRed(req.vrstniRed());
        else if (novoMesto)
            p.setVrstniRed(naslednjiVrstniRed(vsa, req.nadrejenoId()));

        p.setNadrejeno(nadrejeno);
        p.setNaslov(req.naslov().trim());
        p.setOpis(req.opis() == null || req.opis().isBlank() ? null : req.opis().trim());
        p.setDatumOd(req.datumOd());
        p.setDatumDo(req.datumDo());
    }

    private int nivojiPod(Integer id, List<Poglavje> vsa) {
        if (id == null)
            return 0;
        return vsa.stream()
                .filter(x -> Objects.equals(idNadrejenega(x), id))
                .mapToInt(x -> 1 + nivojiPod(x.getId(), vsa))
                .max()
                .orElse(0);
    }

    private int naslednjiVrstniRed(List<Poglavje> vsa, Integer nadrejenoId) {
        return vsa.stream()
                .filter(x -> Objects.equals(idNadrejenega(x), nadrejenoId))
                .mapToInt(Poglavje::getVrstniRed)
                .max()
                .orElse(-1) + 1;
    }

    private Integer idNadrejenega(Poglavje p) {
        return p.getNadrejeno() == null ? null : p.getNadrejeno().getId();
    }

    private Poglavje najdi(List<Poglavje> vsa, Integer poglavjeId) {
        return vsa.stream()
                .filter(x -> x.getId().equals(poglavjeId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Poglavje ne obstaja"));
    }

    private Albumi dostopniAlbum(Integer id, Authentication authentication) {
        Albumi album = albumiDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Album ne obstaja"));
        Pravice.preveriUrejanjeAlbuma(album, authentication);
        return album;
    }

    private ResponseStatusException zahtevekNapacen(String sporocilo) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, sporocilo);
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> napaka(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode())
                .body(Map.of("message", e.getReason() == null ? "Napaka" : e.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, String>> neveljavniPodatki(MethodArgumentNotValidException e) {
        String sporocilo = e.getBindingResult().getFieldErrors().stream()
                .map(n -> n.getDefaultMessage())
                .findFirst()
                .orElse("Podatki niso veljavni");
        return ResponseEntity.badRequest().body(Map.of("message", sporocilo));
    }
}