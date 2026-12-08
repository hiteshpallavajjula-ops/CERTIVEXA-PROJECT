package com.klef.ms.sdp.certivexa.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Lazy
    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String path = request.getServletPath();

        // Allow CORS preflight requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        // Public endpoints
        boolean isPublicEndpoint =
                path.equals("/certivexa/users/")
                || path.equals("/certivexa/users/test")
                || path.equals("/certivexa/users/register")
                || path.equals("/certivexa/users/login")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/actuator");

        // Skip JWT authentication for public endpoints
        if (isPublicEndpoint) {
            chain.doFilter(request, response);
            return;
        }

        // Read Authorization header
        String header = request.getHeader("Authorization");

        // Check Bearer token
        if (header == null || !header.startsWith("Bearer ")) {
            sendErrorResponse(
                    response,
                    401,
                    "Authorization header is missing or invalid"
            );
            return;
        }

        String token = header.substring(7).trim();

        if (token.isEmpty()) {
            sendErrorResponse(
                    response,
                    401,
                    "JWT token is missing"
            );
            return;
        }

        try {

            // Extract email from JWT
            String username = jwtUtil.extractUsername(token);

            // Authenticate only if not already authenticated
            if (SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                // Load user details and role from database
                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(username);

                // Validate JWT
                if (jwtUtil.validateToken(token, userDetails)) {

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authToken);

                } else {
                    sendErrorResponse(
                            response,
                            401,
                            "Invalid or expired token"
                    );
                    return;
                }
            }

        } catch (JwtException | IllegalArgumentException e) {

            sendErrorResponse(
                    response,
                    401,
                    "Invalid or expired token"
            );
            return;

        } catch (Exception e) {

            sendErrorResponse(
                    response,
                    401,
                    "Unable to authenticate user"
            );
            return;
        }

        // Continue request processing
        chain.doFilter(request, response);
    }

    private void sendErrorResponse(
            HttpServletResponse response,
            int status,
            String message)
            throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String jsonResponse =
                "{\"error\":\"Unauthorized\",\"message\":\""
                + message
                + "\"}";

        response.getWriter().write(jsonResponse);
    }
}