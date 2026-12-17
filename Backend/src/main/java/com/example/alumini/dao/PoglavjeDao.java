package com.example.alumini.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.alumini.vao.Poglavje;

public interface  PoglavjeDao extends JpaRepository<Poglavje, Integer>{

    @Query("select p from Poglavje p where p.album.id = :albumId order by p.vrstniRed, p.id")
    List<Poglavje> poglavjaAlbuma(@Param("albumId") Integer albumId);
    
}
