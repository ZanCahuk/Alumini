package com.example.alumini.vao;

import java.time.LocalDate;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "poglavje")
@Getter
@Setter
@NoArgsConstructor
public class Poglavje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "album_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Albumi album;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nadrejeno_id")
    private Poglavje nadrejeno;

    @Column(nullable = false, length = 100)
    private String naslov;

    @Column(length = 2000)
    private String opis;

    private LocalDate datumOd;
    private LocalDate datumDo;

    @Column(nullable = false)
    private int vrstniRed;
}