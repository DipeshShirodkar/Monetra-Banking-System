package spring_security.springsecurity_application.Filters;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import spring_security.springsecurity_application.Service.CustomUserDetailsService;
import spring_security.springsecurity_application.Service.JwtService;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService customUserDetailsService) {
        this.jwtService = jwtService;
        this.customUserDetailsService = customUserDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
// GET  HEADER
    String Header = request.getHeader("Authorization");

// CHECK IF PROPER HEADER IS THEIR
    if(Header == null || !Header.startsWith("Bearer ")) {
        filterChain.doFilter(request, response);
        return;
    }

//REMOVE BEARER  WORD FROM HEADER
    String token = Header.substring(7);

//VALIDATE THE TOKEN
    String name = jwtService.validateToken(token).getSubject();

//VALIDATE USERNAME
    UserDetails validname =  customUserDetailsService.loadUserByUsername(name);

//CREATE AUTHENTICATION
    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken
            = new  UsernamePasswordAuthenticationToken(
                    validname, null, validname.getAuthorities()
        );

//SET  AUTHENTICATION
    SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);

    filterChain.doFilter(request , response);
    }
}
