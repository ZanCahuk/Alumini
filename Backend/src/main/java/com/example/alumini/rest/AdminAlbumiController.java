package com.example.alumini.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;

import com.example.alumini.dao.AlbumiDao;
import com.example.alumini.vao.Albumi;

/**
 * PU17: seznam albumov vseh uporabnikov za administratorja.
 * Urejanje in brisanje gre prek AlbumiController (PUT/DELETE /albumi/{id}), ki adminu to dovoli.
 */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/admin/albumi")
public class AdminAlbumiController {

    @Autowired
    private AlbumiDao albumiDao;

    @GetMapping
    public PagedModel<Albumi> seznam(
            @RequestParam(defaultValue = "") String q,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return new PagedModel<>(albumiDao.iskanjeVseh(q, pageable));
    }
}
