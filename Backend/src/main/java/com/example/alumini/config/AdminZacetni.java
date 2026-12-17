package com.example.alumini.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.alumini.dao.UserDao;
import com.example.alumini.vao.User;
import com.example.alumini.vao.Vloga;

/**
 * Ob zagonu ustvari prvega administratorja, če v bazi še ni nobenega.
 * Podatki so v application-local.properties (alumini.admin.*), nikoli v kodi.
 */
@Configuration
public class AdminZacetni {

    private static final Logger log = LoggerFactory.getLogger(AdminZacetni.class);

    // Ime metode ne sme biti "commandLineRunner" - tak bean že obstaja v AluminiApplication.
    @Bean
    CommandLineRunner zacetniAdministrator(UserDao userDao,
                                           PasswordEncoder passwordEncoder,
                                           @Value("${alumini.admin.username:}") String username,
                                           @Value("${alumini.admin.email:}") String email,
                                           @Value("${alumini.admin.password:}") String password) {
        return args -> {
            if (userDao.existsByVloga(Vloga.ADMIN)) {
                return;
            }
            if (username.isBlank() || email.isBlank() || password.isBlank()) {
                log.warn("V bazi ni administratorja, alumini.admin.* pa ni nastavljen v application-local.properties.");
                return;
            }
            if (userDao.existsByUsername(username) || userDao.existsByEmail(email)) {
                log.warn("Administratorja ni mogoče ustvariti: uporabniško ime ali e-pošta '{}' je že zasedena.", username);
                return;
            }

            User admin = new User(username, email, passwordEncoder.encode(password));
            admin.setVloga(Vloga.ADMIN);
            admin.setBlokiran(false);
            userDao.save(admin);
            log.info("Ustvarjen začetni administrator '{}'.", username);
        };
    }
}
