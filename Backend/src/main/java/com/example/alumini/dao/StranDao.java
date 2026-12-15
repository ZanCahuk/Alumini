package com.example.alumini.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.alumini.vao.Stran;

public interface StranDao extends JpaRepository<Stran, Integer> {

    @Query("select s from Stran s where s.album.id = :albumId order by s.vrstniRed, s.id")
    List<Stran> straniAlbuma(@Param("albumId") Integer albumId);
}
