package com.example.alumini.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PoglavjeRequest(
        Integer nadrejenoId,

        @NotBlank(message = "Naslov poglavja")
        // Enako kot stolpec v bazi (Poglavje.naslov, length = 100) in AC-02.
        @Size(max = 100, message = "Naslov je lahko dolg največ 100 znakov")
        String naslov,

        @Size(max = 2000, message = "Opis je lahko dolg največ 2000 znakov")
        String opis,

        LocalDate datumOd,

        LocalDate datumDo,


        @Min(value = 0, message = "Vrstni red ne sme biti negativen")
        Integer vrstniRed) {
}