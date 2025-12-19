package com.nadiabader.user_product_api.filter;

import com.nadiabader.user_product_api.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private JwtService jwtService;
    JwtAuthFilter(JwtService jwtService){
        this.jwtService = jwtService;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        String token = null;
        String username = null;
        String role = null;
        List<String> auths = null;
        if (header != null && header.startsWith("Bearer ")){
            token = header.substring(7);
            System.out.println("Token Extracted Successfully");
        }

        if(token != null && jwtService.validateToken(token)){
                username = jwtService.extractUsername(token);
                role = jwtService.extractRole(token);
                auths = jwtService.extractAuthorities(token);
            System.out.println(auths);



        }else {
            System.out.println("Token is null or Invalid");
        }


        List<GrantedAuthority> authorities = new ArrayList<>();
        if (role != null && !role.isBlank()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role)); // مهم لـ hasRole
        }
        if (auths != null) {
            for (String a : auths) {
                authorities.add(new SimpleGrantedAuthority(a)); // لـ hasAuthority
            }
        }


        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null){
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(username, null, authorities);
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
        }
        filterChain.doFilter(request, response);
        System.out.println("Jwt done");
    }
}
