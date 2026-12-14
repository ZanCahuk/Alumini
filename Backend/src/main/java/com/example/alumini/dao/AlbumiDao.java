package com.example.alumini.dao;

import com.example.alumini.vao.Albumi;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AlbumiDao extends JpaRepository<Albumi, Integer> {

    // Zavihek "Albumi": samo albumi prijavljenega uporabnika.
    @Query("select a from Albumi a where a.lastnik.username = :lastnik order by a.id")
    List<Albumi> albumiLastnika(@Param("lastnik") String lastnik);

    @Query("""
            select a from Albumi a
            where a.lastnik.username = :lastnik
              and (lower(a.name) like lower(concat('%', :q, '%'))
                   or lower(a.description) like lower(concat('%', :q, '%')))
            """)
    Page<Albumi> iskanjeLastnika(@Param("lastnik") String lastnik, @Param("q") String q, Pageable pageable);

    // Iskanje samo med objavljenimi albumi (zavihek "Objavljeni", viden vsem).
    // Albumi blokiranih uporabnikov niso vidni (PU16).
    @Query("""
            select a from Albumi a left join a.lastnik l
            where a.status = 'PUBLIC'
              and (l is null or l.blokiran is null or l.blokiran = false)
              and (lower(a.name) like lower(concat('%', :q, '%'))
                   or lower(a.description) like lower(concat('%', :q, '%')))
            """)
    Page<Albumi> iskanjeObjavljenih(@Param("q") String q, Pageable pageable);

    // Administracija (PU17): vsi albumi, iskanje po imenu albuma ali lastnika.
    @Query("""
            select a from Albumi a left join a.lastnik l
            where lower(a.name) like lower(concat('%', :q, '%'))
               or lower(l.username) like lower(concat('%', :q, '%'))
            """)
    Page<Albumi> iskanjeVseh(@Param("q") String q, Pageable pageable);
}
