package com.example.alumini.dto;

import java.time.LocalDateTime;

import com.example.alumini.vao.User;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDto {

    private Long id;
    private String username;
    private String email;
    private LocalDateTime casKreiranja;
    private String vloga;
    private boolean blokiran;
    private String razlogBlokade;

    // Entiteta User vsebuje zakodirano geslo, zato navzven vedno pošiljamo ta DTO.
    public static UserDto iz(User u) {
        return new UserDto(u.getId(), u.getUsername(), u.getEmail(), u.getCasKreiranja(),
                u.dejanskaVloga().name(), u.jeBlokiran(), u.getRazlogBlokade());
    }
}
