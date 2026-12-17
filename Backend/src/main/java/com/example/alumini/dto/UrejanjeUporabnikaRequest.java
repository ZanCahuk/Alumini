package com.example.alumini.dto;

import com.example.alumini.vao.Vloga;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

// Kar administrator pošlje ob urejanju uporabnika (PU16).
@Data
public class UrejanjeUporabnikaRequest {

    @NotBlank(message = "Ime ne sme biti prazno")
    @Size(min = 3, max = 50, message = "Ime mora imeti od 3 do 50 znakov")
    private String username;

    @NotBlank(message = "E-pošta ne sme biti prazna")
    @Email(message = "E-pošta ni veljavna")
    private String email;

    @NotNull(message = "Vloga je obvezna")
    private Vloga vloga;

    private boolean blokiran;

    @Size(max = 255, message = "Razlog blokade je predolg")
    private String razlogBlokade;
}
