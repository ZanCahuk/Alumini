package com.example.alumini.dao;

import com.example.alumini.vao.Albumi;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlbumiDao extends JpaRepository<Albumi, Integer> {

    Page<Albumi> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String name, String description, Pageable pageable);

    // Iskanje samo med objavljenimi albumi (zavihek "Objavljeni", viden vsem).
    Page<Albumi> findByStatusAndNameContainingIgnoreCaseOrStatusAndDescriptionContainingIgnoreCase(
            String status1, String name, String status2, String description, Pageable pageable);

    default Page<Albumi> iskanjeObjavljenih(String q, Pageable pageable) {
        return findByStatusAndNameContainingIgnoreCaseOrStatusAndDescriptionContainingIgnoreCase(
                "PUBLIC", q, "PUBLIC", q, pageable);
    }
}