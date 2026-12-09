package com.example.alumini;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.alumini.security.JwtService;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

public class JwtServiceTest {

    private static final String VELJAVEN_KLJUC = Base64.getEncoder().encodeToString(
        "01234567890123456789012345678901".getBytes());

    private static final String FAKE_KLJUC = Base64.getEncoder().encodeToString(
        "ABCDEFGHIJKLMNOPQRSTUVWXYZ012345".getBytes());
    
        private JwtService service;

        @BeforeEach //zagon pred vsakim testom
        void setUp(){
            service = new JwtService(VELJAVEN_KLJUC, 60000);
        }

        //1. pozitiven test- token vsebuje pravo ime
        @Test 
        @DisplayName ("Ustvarjen token vsebuje pravo uporabniško ime")
        void test1(){
            
            String token = service.generateToken("Žiga");

            String username = service.extractUsername(token);

            assertEquals("Žiga", username);
        }

        //2. pozitiven test- token ima obliko JWT (glava,vsebina, podpis)
        @Test 
        @DisplayName ("Žeton ima tri dele ločene z piko")
        void test2(){
            String token = service.generateToken("Žiga");

            assertEquals(3, token.split("\\.").length);
        }

        //3. negativen test- tekst ni veljaven token
        @Test
        @DisplayName ("Neveljaven tekst vrže JwtException")
        void test3(){
            assertThrows(JwtException.class, () -> service.extractUsername("to ni zeton"));
        } 

        //4. negativen test- token z drugim kljucem je zavrnjen
        @Test 
        @DisplayName ("Žeton z napacnim zapisom je zavrnjen")
        void test4(){
            String tujiToken = new JwtService(FAKE_KLJUC, 60000).generateToken("Žiga");

            assertThrows(JwtException.class, () -> service.extractUsername(tujiToken));
        }

        //5. negativen test- token je potekel
        @Test 
        @DisplayName ("Potekel žeton vrže ExpiredJwtException")
        void test5(){
            String expired = new JwtService(VELJAVEN_KLJUC, -1000).generateToken("Žiga");

            assertThrows(ExpiredJwtException.class, () -> service.extractUsername(expired));
        }
}
