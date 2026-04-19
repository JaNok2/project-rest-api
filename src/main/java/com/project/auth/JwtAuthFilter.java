package com.project.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
// JWT authentication filter executed once per request
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtUtil jwt; private final SecurityUsers uds;
    public JwtAuthFilter(JwtUtil j, SecurityUsers u){ this.jwt=j; this.uds=u; }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        // allow CORS preflight to pass through without auth
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        // read Authorization header: expected "Bearer <token>"
        String h = req.getHeader("Authorization");
        if (h != null && h.startsWith("Bearer ")) {
            try {
                var claims = jwt.parse(h.substring(7));
                String login = claims.getSubject();
                // load user details and build authenticated token
                var ud = uds.loadUserByUsername(login);
                var auth = new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());
                // set authentication in security context for this request
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(req, res);
    }
}

