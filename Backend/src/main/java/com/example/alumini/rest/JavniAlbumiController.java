package com.example.alumini.rest;

import com.example.alumini.dao.AlbumSlikeDao;
import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.dao.PoglavjeDao;
import com.example.alumini.dto.PoglavjeDto;
import com.example.alumini.dto.StranDto;
import com.example.alumini.service.StraniService;
import com.example.alumini.vao.Stran;
import com.example.alumini.vao.Albumi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Javni del aplikacije: vrne samo albume s statusom PUBLIC.
 * Zasebni album je tu enak neobstoječemu (404), zato se njegov obstoj ne razkrije.
 */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/javno/albumi")
public class JavniAlbumiController {

    private static final String OBJAVLJEN = "PUBLIC";

    @Autowired
    private AlbumiDao albumiDao;

    @Autowired
    private AlbumSlikeDao albumSlikeDao;

    @Autowired
    private PoglavjeDao poglavjeDao;

    @Autowired
    private StraniService straniService;

    // Najnovejši objavljeni albumi najprej.
    @GetMapping
    public PagedModel<Albumi> seznam(
            @RequestParam(defaultValue = "") String q,
            @PageableDefault(size = 6, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(albumiDao.iskanjeObjavljenih(q, pageable));
    }

    @GetMapping("/{id}")
    public Albumi album(@PathVariable("id") Integer id) {
        return objavljenAlbum(id);
    }

    @GetMapping("/{id}/slike")
    public List<PostavitevDto> postavitev(@PathVariable("id") Integer id,
                                          @RequestParam(value = "stranId", required = false) Integer stranId) {
        Stran stran = straniService.stran(objavljenAlbum(id), stranId);
        return albumSlikeDao.findByStranIdOrderByZIndex(stran.getId()).stream()
                .map(PostavitevDto::from)
                .toList();
    }

    // Strani objavljenega albuma po vrstnem redu (samo branje).
    @GetMapping("/{id}/strani")
    public List<StranDto> strani(@PathVariable("id") Integer id) {
        return straniService.strani(objavljenAlbum(id)).stream()
                .map(StranDto::iz)
                .toList();
    }

    // Poglavja objavljenega albuma za javni ogled (samo branje), urejena po vrstnem redu.
    // Zaseben album ali album blokiranega lastnika vrne 404, kot ostali javni klici.
    @GetMapping("/{id}/poglavja")
    @Transactional(readOnly = true)
    public List<PoglavjeDto> poglavja(@PathVariable("id") Integer id) {
        objavljenAlbum(id);
        return poglavjeDao.poglavjaAlbuma(id).stream()
                .map(PoglavjeDto::iz)
                .toList();
    }

    private Albumi objavljenAlbum(Integer id) {
        return albumiDao.findById(id)
                .filter(a -> OBJAVLJEN.equals(a.getStatus()))
                // Album blokiranega uporabnika ni več viden v javnem delu (PU16).
                .filter(a -> a.getLastnik() == null || !a.getLastnik().jeBlokiran())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Album ni objavljen ali ne obstaja"));
    }
}
