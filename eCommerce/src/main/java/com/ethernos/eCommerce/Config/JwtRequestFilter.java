package com.ethernos.eCommerce.Config;

import com.ethernos.eCommerce.Models.UserContext;
import com.ethernos.eCommerce.Service.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.rmi.ServerException;
import java.util.List;

//
//@Component
//public class JwtRequestFilter extends OncePerRequestFilter {
//   @Autowired
//    private JwtService jwtUtil;
//
//   @Autowired
//    private UserContext userContext;
//
//   @Override
//    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws  IOException, ServletException {
//
//        String path = request.getServletPath();
//        if (path.startsWith("/auth")){
//            filterChain.doFilter(request, response);
//            return ;
//        }
//
//        final String authHeader = request.getHeader("Authorization");
//       System.out.println("authHeader :"  + authHeader);
//
//       if (authHeader != null && authHeader.startsWith("Bearer ")) {
//           String token = authHeader.substring(7);
//           try {
//               String email = jwtUtil.extractEmail(token);
//               String role = jwtUtil.extractRole(token);
//               Long userId = jwtUtil.extractUserId(token);
//
//               System.out.println("Token validated successfully");
//               System.out.println("Email: " + email);
//               System.out.println("Role: " + role);
//               System.out.println("userId: " + userId);
//
//               userContext.setEmail(email);
//               userContext.setRole(role);
//               userContext.setUserId(userId);
//
////               String source = request.getHeader("X-Source");
////               if (!"api-gateway".equalsIgnoreCase(source)) {
////                   System.out.println("Request not from API Gateway. Rejecting.");
////                   response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
////                   return;
////               }
//
//
//               UsernamePasswordAuthenticationToken authentication =
//                       new UsernamePasswordAuthenticationToken(email, null, List.of()); // optionally add roles
//
//               authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//               SecurityContextHolder.getContext().setAuthentication(authentication);
//
//           } catch (ExpiredJwtException e) {
//               System.out.println("Token expired.");
//               response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//               return;
//           } catch (Exception e) {
//               System.out.println("Invalid token.");
//               response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//               return;
//           }
//       } else {
//           System.out.println("Missing or malformed Authorization header.");
//           response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//           return;
//       }
//      // ✅ Continue only after setting context
//           filterChain.doFilter(request, response);
//       }
//
//
//   }
//

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtUtil;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);
        String role = jwtUtil.extractRole(token); // <-- your method to extract role from claims

        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

            // ✅ Assign ROLE_ prefix
            List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }
}
