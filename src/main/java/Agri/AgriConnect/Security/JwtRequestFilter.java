package Agri.AgriConnect.Security;

import Agri.AgriConnect.Util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtRequestFilter extends OncePerRequestFilter {

    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        String jwt = null;
        String username = null;
        String tokenRole = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);

            try {
                username = jwtUtil.extractUsername(jwt);
                tokenRole = jwtUtil.extractRole(jwt);
            } catch (Exception e) {
                log.error("Invalid JWT token");
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            if (jwtUtil.validateToken(jwt, userDetails)) {
                Collection<? extends GrantedAuthority> authorities = resolveScopedAuthorities(userDetails, tokenRole);
                if (authorities != null) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    authorities
                            );
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                } else {
                    log.warn("JWT role '{}' is not assigned to user '{}'", tokenRole, username);
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private Collection<? extends GrantedAuthority> resolveScopedAuthorities(
            UserDetails userDetails,
            String tokenRole) {

        if (tokenRole == null || tokenRole.isBlank()) {
            return userDetails.getAuthorities();
        }

        String expectedAuthority = "ROLE_" + tokenRole.trim();
        boolean hasAuthority = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(expectedAuthority));

        if (!hasAuthority) {
            return null;
        }

        return List.of(new SimpleGrantedAuthority(expectedAuthority));
    }
}
