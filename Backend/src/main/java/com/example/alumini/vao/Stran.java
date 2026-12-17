package com.example.alumini.vao;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Stran albuma: vsaka ima svoje platno s slikami (AlbumSlike.stran).
 * Strani so v albumu razvrščene po vrstniRed. Poglavje se »začne« na strani,
 * ki ima nastavljeno polje poglavje; vse naslednje strani spadajo vanj,
 * dokler se ne začne naslednje poglavje.
 */
@Entity
@Table(name = "stran")
@Getter
@Setter
@NoArgsConstructor
public class Stran {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "album_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Albumi album;

    // Poglavje, ki se začne na tej strani (neobvezno). Ob brisanju poglavja se polje samo izprazni.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poglavje_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Poglavje poglavje;

    @Column(nullable = false)
    private int vrstniRed;
}
