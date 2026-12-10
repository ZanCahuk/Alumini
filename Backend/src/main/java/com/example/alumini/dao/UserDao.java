package com.example.alumini.dao;

import com.example.alumini.vao.User;
import com.example.alumini.vao.Vloga;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserDao extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByVloga(Vloga vloga);

    long countByVloga(Vloga vloga);

    // Enoličnost pri urejanju: isti podatek ima lahko le uporabnik sam.
    boolean existsByUsernameAndIdNot(String username, Long id);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // Iskanje za administracijo (PU16).
    Page<User> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String username, String email, Pageable pageable);
}
