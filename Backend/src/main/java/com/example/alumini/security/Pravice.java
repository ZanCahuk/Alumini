package com.example.alumini.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import com.example.alumini.vao.Albumi;
import com.example.alumini.vao.Slike;

/** Preverjanje pravic, ki ga ni mogoče izraziti s pravili v SecurityConfig. */
public final class Pravice {

    private Pravice() {
    }

    public static boolean jeAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    /** Vrne uporabniško ime prijavljenega uporabnika ali zavrne zahtevo (401). */
    public static String zahtevajPrijavo(Authentication auth) {
        if (auth == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Najprej se prijavi");
        }
        return auth.getName();
    }

    /** Sliko sme videti, urejati ali brisati lastnik ali administrator. */
    public static void preveriDostopDoSlike(Slike slika, Authentication auth) {
        String ime = zahtevajPrijavo(auth);
        if (!jeAdmin(auth) && !ime.equals(slika.getLastnikUsername())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Slika ni tvoja");
        }
    }

    /**
     * Album sme urejati ali brisati lastnik ali administrator.
     * Album brez lastnika (ustvarjen pred uvedbo lastništva) ureja samo administrator.
     */
    public static void preveriUrejanjeAlbuma(Albumi album, Authentication auth) {
        if (auth == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Za urejanje albuma se moraš prijaviti");
        }
        if (jeAdmin(auth)) {
            return;
        }
        String lastnik = album.getLastnikUsername();
        if (lastnik == null || !lastnik.equals(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Album lahko ureja samo lastnik ali administrator");
        }
    }
}
