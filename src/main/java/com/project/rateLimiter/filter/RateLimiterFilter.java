//package com.project.rateLimiter.filter;
//
//import com.project.rateLimiter.service.RateLimiterService;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//
//@Component
//@RequiredArgsConstructor
//public class RateLimiterFilter extends OncePerRequestFilter {
//
//    private final RateLimiterService rateLimiterService;
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain filterChain)
//            throws ServletException, IOException {
//
//        String userId = request.getHeader("X-User-Id");
//
//        if (userId == null) {
//            userId = request.getRemoteAddr();
//        }
//
//        String apiPath = request.getRequestURI();
//
//        boolean allowed = rateLimiterService.allowRequest(userId, apiPath);
//
//        if (!allowed) {
//            response.setStatus(429);
//            response.getWriter().write("Too Many Requests");
//            return;
//        }
//
//        filterChain.doFilter(request, response);
//    }
//}