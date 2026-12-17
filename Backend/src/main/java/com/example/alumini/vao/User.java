package com.example.alumini.vao;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;


 
@Entity 
@Table(name= "users")
@Data
@NoArgsConstructor
public class User {

    @Id 
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @Column (nullable=false, unique= true)
    private String username;

    @Column (nullable= false, unique= true)
    private String email;

    @Column (nullable= false)
    private String password;

    private LocalDateTime casKreiranja = LocalDateTime.now();

    // Obstoječi uporabniki imajo v teh stolpcih null, zato ne primitivni tipi:
    // null vloga pomeni USER, null blokiran pomeni false.
    @Enumerated(EnumType.STRING)
    private Vloga vloga = Vloga.USER;

    private Boolean blokiran = false;

    private String razlogBlokade;


    public User(String username, String email, String password){

        this.username = username;
        this.email = email;
        this.password = password;
    }

    public Vloga dejanskaVloga() {
        return vloga == null ? Vloga.USER : vloga;
    }

    public boolean jeAdmin() {
        return dejanskaVloga() == Vloga.ADMIN;
    }

    public boolean jeBlokiran() {
        return Boolean.TRUE.equals(blokiran);
    }


}
