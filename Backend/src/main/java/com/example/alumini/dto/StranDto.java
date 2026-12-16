package com.example.alumini.dto;

import com.example.alumini.vao.Stran;

public record StranDto(Integer id, Integer albumId, int vrstniRed, Integer poglavjeId) {

    public static StranDto iz(Stran s) {
        return new StranDto(s.getId(), s.getAlbum().getId(), s.getVrstniRed(),
                s.getPoglavje() == null ? null : s.getPoglavje().getId());
    }
}
