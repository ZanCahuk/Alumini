package com.example.alumini.dao;

import com.example.alumini.vao.AlbumSlike;
import com.example.alumini.vao.Stran;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AlbumSlikeDao extends JpaRepository<AlbumSlike, Integer> {

    @Query("select a from AlbumSlike a where a.album.id = :albumId order by a.zIndex")
    List<AlbumSlike> findByAlbumIdOrderByZIndex(@Param("albumId") Integer albumId);

    @Query("select a from AlbumSlike a where a.stran.id = :stranId order by a.zIndex")
    List<AlbumSlike> findByStranIdOrderByZIndex(@Param("stranId") Integer stranId);

    @Modifying
    @Query("delete from AlbumSlike a where a.album.id = :albumId")
    void deleteByAlbumId(@Param("albumId") Integer albumId);

    // Briše samo postavitve ene strani.
    @Modifying
    @Query("delete from AlbumSlike a where a.stran.id = :stranId")
    void deleteByStranId(@Param("stranId") Integer stranId);

    // Postavitve albuma brez strani (stari albumi) prenese na dano stran.
    @Modifying
    @Query("update AlbumSlike a set a.stran = :stran where a.album.id = :albumId and a.stran is null")
    void dodeliStran(@Param("albumId") Integer albumId, @Param("stran") Stran stran);
}