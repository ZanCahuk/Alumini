package com.example.alumini.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.alumini.dao.UserDao;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDao userDao;

    public JwtAuthFilter(JwtService jwtService, UserDao userDao) {
        this.jwtService = jwtService;
        this.userDao = userDao;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            try {
                String username = jwtService.extractUsername(header.substring(7));
                // Vlogo in blokado beremo iz baze, ne iz tokena: blokada velja takoj,
                // ne šele ko token poteče. Blokiran ali izbrisan uporabnik ni prijavljen.
                userDao.findByUsername(username)
                        .filter(u -> !u.jeBlokiran())
                        .ifPresent(u -> {
                            var pravica = new SimpleGrantedAuthority("ROLE_" + u.dejanskaVloga().name());
                            var auth = new UsernamePasswordAuthenticationToken(u.getUsername(), null, List.of(pravica));
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        });
            } catch (JwtException | IllegalArgumentException e) {

            }
        }

        chain.doFilter(request, response);
    }
}
