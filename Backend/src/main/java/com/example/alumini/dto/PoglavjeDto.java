package com.example.alumini.dto;
import java.time.LocalDate;

import com.example.alumini.vao.Poglavje;

public record PoglavjeDto(
    Integer id,
    Integer albumId,
    Integer nadrejenoId,
    String naslov,
    String opis,
    LocalDate datumOd,
    LocalDate datumDo,
    int vrstniRed)
    {
        public static PoglavjeDto iz(Poglavje p){
            return new PoglavjeDto(p.getId(), p.getAlbum().getId(), p.getNadrejeno() == null ? null : p.getNadrejeno().getId(),
             p.getNaslov(), p.getOpis(), p.getDatumOd(), p.getDatumDo(), p.getVrstniRed());
        }

    }

