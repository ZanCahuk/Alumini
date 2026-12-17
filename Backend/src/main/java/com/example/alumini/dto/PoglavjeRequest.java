package com.example.alumini.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PoglavjeRequest(
        Integer nadrejenoId,

        @NotBlank(message = "Naslov poglavja")
        @Size(max = 150, message = "Naslov je lahko dolg največ 150 znakov")
        String naslov,

        @Size(max = 2000, message = "Opis je lahko dolg največ 2000 znakov")
        String opis,

        LocalDate datumOd,

        LocalDate datumDo,


        @Min(value = 0, message = "Vrstni red ne sme biti negativen")
        Integer vrstniRed) {
}