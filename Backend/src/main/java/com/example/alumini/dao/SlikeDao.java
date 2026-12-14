package com.example.alumini.dao;

import com.example.alumini.vao.Slike;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
// import org.springframework.data.repository.CrudRepository;


public interface SlikeDao extends JpaRepository<Slike, Integer> {

    @Query("select s from Slike s where s.lastnik.username = :lastnik order by s.id")
    List<Slike> slikeLastnika(@Param("lastnik") String lastnik);

    @Query("""
            select s from Slike s
            where s.lastnik.username = :lastnik
              and (lower(s.name) like lower(concat('%', :q, '%'))
                   or lower(s.type) like lower(concat('%', :q, '%')))
            """)
    Page<Slike> iskanjeLastnika(@Param("lastnik") String lastnik, @Param("q") String q, Pageable pageable);

    Optional<Slike> findById(Integer Id);

}
