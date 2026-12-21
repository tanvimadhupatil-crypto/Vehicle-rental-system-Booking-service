package com.vehiclerental.booking.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 100% Centralized Gateway Security:
 * Downstream services trust the authenticated headers ('X-User-Email', 'X-User-Role')
 * injected by the API Gateway after centralized JWT verification.
 */
@Component
public class GatewayAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String gatewayEmail = request.getHeader("X-User-Email");
        String gatewayRole = request.getHeader("X-User-Role");

        if (gatewayEmail != null && !gatewayEmail.isBlank() &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

            if (gatewayRole == null || gatewayRole.isBlank()) {
                gatewayRole = "USER";
            }
            if (!gatewayRole.startsWith("ROLE_")) {
                gatewayRole = "ROLE_" + gatewayRole.toUpperCase();
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            gatewayEmail,
                            null,
                            List.of(new SimpleGrantedAuthority(gatewayRole))
                    );
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}
