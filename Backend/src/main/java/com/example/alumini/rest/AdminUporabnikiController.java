package com.example.alumini.rest;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.alumini.dao.UserDao;
import com.example.alumini.dto.UrejanjeUporabnikaRequest;
import com.example.alumini.dto.UserDto;
import com.example.alumini.vao.User;
import com.example.alumini.vao.Vloga;

import jakarta.validation.Valid;

/**
 * PU16: administrator ureja uporabniške profile.
 * Dostop samo za ADMIN (pravilo /api/admin/** v SecurityConfig).
 * Odgovor je vedno UserDto, nikoli entiteta User (ta vsebuje zakodirano geslo).
 */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/admin/uporabniki")
public class AdminUporabnikiController {

    @Autowired
    private UserDao userDao;

    @GetMapping
    public PagedModel<UserDto> seznam(
            @RequestParam(defaultValue = "") String q,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return new PagedModel<>(userDao
                .findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q, pageable)
                .map(UserDto::iz));
    }

    @GetMapping("/{id}")
    public UserDto uporabnik(@PathVariable("id") Long id) {
        return UserDto.iz(najdi(id));
    }

    @PutMapping("/{id}")
    @Transactional
    public UserDto uredi(@PathVariable("id") Long id,
                         @Valid @RequestBody UrejanjeUporabnikaRequest req,
                         Authentication authentication) {
        User user = najdi(id);
        String username = req.getUsername().trim();
        String email = req.getEmail().trim();
        boolean sebe = user.getUsername().equals(authentication.getName());

        if (userDao.existsByUsernameAndIdNot(username, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Uporabniško ime je že zasedeno");
        if (userDao.existsByEmailIgnoreCaseAndIdNot(email, id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-pošta je že v uporabi");

        // PU16, 5b: zadnjemu administratorju vloge ni mogoče odvzeti.
        if (user.jeAdmin() && req.getVloga() != Vloga.ADMIN && userDao.countByVloga(Vloga.ADMIN) <= 1)
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Zadnjemu administratorju ni mogoče odvzeti vloge");

        if (req.isBlokiran() && sebe)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Administrator ne more blokirati samega sebe");

        // PU16, 5a: blokada zahteva razlog.
        String razlog = req.getRazlogBlokade() == null ? "" : req.getRazlogBlokade().trim();
        if (req.isBlokiran() && razlog.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vnesi razlog blokade");

        user.setUsername(username);
        user.setEmail(email);
        user.setVloga(req.getVloga());
        user.setBlokiran(req.isBlokiran());
        user.setRazlogBlokade(req.isBlokiran() ? razlog : null);

        return UserDto.iz(userDao.save(user));
    }

    // Frontend prikaže točen razlog zavrnitve (npr. zadnji administrator, zasedena e-pošta).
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

    private User najdi(Long id) {
        return userDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Uporabnik ne obstaja"));
    }
}
