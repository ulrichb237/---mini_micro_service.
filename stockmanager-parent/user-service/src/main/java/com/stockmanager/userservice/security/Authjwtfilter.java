package com.stockmanager.userservice.security;


import com.stockmanager.userservice.service.CustomUserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class Authjwtfilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private CustomUserService customUserDetailsService;

    @Override
    public void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //recuperer le token du header

        String AUTH_HEADER =request.getHeader("Authorization");
        String token = null;
        String username=null;
        //verifier si le token est present
        if (AUTH_HEADER != null && AUTH_HEADER.startsWith("Bearer ")) {
            token=AUTH_HEADER.substring(7);
            try {
                username = jwtUtil.extractUsername(token);
            } catch (Exception e) {
                // Gérer les tokens invalides (expiration, signature invalide) ici
                System.err.println("Token JWT invalide ou expiré: " + e.getMessage());
                // Retourner 401 Unauthorized pour tokens invalides
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Token JWT invalide ou expiré");
                return; // Arrêter le traitement
            }

        }
        if (username!=null && SecurityContextHolder.getContext().getAuthentication()==null){

            UserDetails userDetails =customUserDetailsService.loadUserByUsername(username);
            if (jwtUtil.validateToken(username,userDetails,token)){
                //creer l'authentification
                UsernamePasswordAuthenticationToken authtoken=   new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
                // avoir plus de details sur la requete
                authtoken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authtoken);
            }

        }
        filterChain.doFilter(request,response);


    }
}
