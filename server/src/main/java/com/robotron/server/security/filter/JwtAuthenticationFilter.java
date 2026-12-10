package com.robotron.server.security.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.robotron.server.security.jwt.JwtUtils;
import com.robotron.server.service.SecurityService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final SecurityService securityService;

    public JwtAuthenticationFilter(JwtUtils jwtUtils) {
        this(jwtUtils, null);
    }

    @Autowired
    public JwtAuthenticationFilter(JwtUtils jwtUtils, SecurityService securityService) {
        this.jwtUtils = jwtUtils;
        this.securityService = securityService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String token = extractToken(request);

        if (token != null) {
            try {
                DecodedJWT decodedJWT = jwtUtils.validateToken(token);
                String login = decodedJWT.getSubject();

                if (login != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    List<SimpleGrantedAuthority> authorities = resolveAuthorities(login, decodedJWT);

                    if (!authorities.isEmpty()) {
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(login, null, authorities);
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("access_token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    private List<SimpleGrantedAuthority> resolveAuthorities(String login, DecodedJWT decodedJWT) {
        if (securityService != null) {
            Optional<Set<String>> liveAuthorities = securityService.findActiveAuthoritiesByLogin(login);
            if (liveAuthorities.isPresent()) {
                return liveAuthorities.get().stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();
            }
            return List.of();
        }

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        String role = decodedJWT.getClaim("role").asString();
        List<String> permissions = decodedJWT.getClaim("permissions").asList(String.class);

        if (role != null) {
            authorities.add(new SimpleGrantedAuthority(role));
        }
        if (permissions != null) {
            for (String permission : permissions) {
                authorities.add(new SimpleGrantedAuthority(permission));
            }
        }
        return authorities;
    }
}
