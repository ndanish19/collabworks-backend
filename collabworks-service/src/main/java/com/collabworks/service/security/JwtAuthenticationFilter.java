package com.collabworks.service.security;

import com.collabworks.api.entity.Role;
import com.collabworks.api.entity.User;
import com.collabworks.service.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            String token = authHeader.substring(7);

            if (jwtService.validateToken(token)) {

                String email = jwtService.extractEmail(token);

                Optional<User> userOptional = userRepository.findByEmail(email);

                if (userOptional.isPresent()
                        && SecurityContextHolder.getContext().getAuthentication() == null) {

                    User user = userOptional.get();
                    List<GrantedAuthority> authorities;

                    Role role = user.getRole();

                    if (role != null && role.getRoleName() != null) {
                        authorities = Collections.singletonList(
                                new SimpleGrantedAuthority("ROLE_" + role.getRoleName())
                        );
                    } else {
                        // User exists but has no role assigned yet.
                        // They stay authenticated but have no role-based permissions.
                        authorities = Collections.emptyList();
                    }

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    authorities
                            );

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}