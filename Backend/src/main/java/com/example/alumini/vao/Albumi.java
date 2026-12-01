package com.example.alumini.vao;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import jakarta.persistence.ManyToOne; // JPA
import jakarta.persistence.JoinColumn; // JPA
import com.fasterxml.jackson.annotation.JsonIgnore; // Jackson

@Data
@Entity
public class Albumi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private String description;
    private String status;

    @ManyToOne // en uporabnek ma lejko več albumov, vsak album pa enoga lastnika. Ta oznaka je tuj važna, vače Hibernate nebe znau ka more pa se backend nebi zagnau.
    @JoinColumn(name = "lastnik_id") // dolouča imej stolpca v tabele albumi
    @JsonIgnore
    private User lastnik;

    public Albumi(Integer id, String name, String description, String status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
    }

    public Albumi() {
    }

    public Long getLastnikId() { // z JsonIgnore smo skrile cejloga Usera / lastnika, zatou trbej frontende nekak povedate katere user je zdaj to
        return lastnik == null ? null : lastnik.getId(); // Spring vsako metod kera se začne z get, automatsko dene v JSON
    }

    public String getLastnikUsername() {
        return lastnik == null ? null : lastnik.getUsername();
    }
}