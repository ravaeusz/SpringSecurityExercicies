package com.teste.praticar.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SecurityFilter extends OncePerRequestFilter {

    private final TokenConfig tokenConfig;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        if (request.getServletPath().startsWith("/h2-console")) {
            filterChain.doFilter(request, response);
            return;
        }

    String authorizedHeader = request.getHeader("Authorization");

    if(Strings.isNotEmpty(authorizedHeader) && authorizedHeader.startsWith("Bearer ")){
        String token = authorizedHeader.substring("Bearer ".length());
        Optional<JWTUserData> optUser = tokenConfig.validate(token);

        if (optUser.isPresent()){
            JWTUserData jwtUserData = optUser.get();
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(jwtUserData, null);
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        }
    }
        filterChain.doFilter(request,response);
    }
}
