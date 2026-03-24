package com.slackclone.web.filters;

import com.slackclone.util.JwtUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter(urlPatterns = {"/chat.jsp", "/"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String path = request.getRequestURI();

        // Check for JWT token in cookies
        Cookie[] cookies = request.getCookies();
        boolean authenticated = false;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("jwt_token".equals(cookie.getName())) {
                    if (JwtUtil.validateToken(cookie.getValue())) {
                        authenticated = true;
                        // Set standard attributes for JSPs
                        request.setAttribute("username", JwtUtil.extractClaims(cookie.getValue()).get("username")); 
                        request.setAttribute("userId", JwtUtil.getUserIdFromToken(cookie.getValue()));
                        break;
                    }
                }
            }
        }

        if (authenticated) { 
            if (path.equals("/") || path.equals("/index.jsp")) {
                response.sendRedirect(request.getContextPath() + "/chat.jsp");
                return; 
            }
            filterChain.doFilter(request, response);
        } else {
            if (path.equals("/chat.jsp")) {
                response.sendRedirect(request.getContextPath() + "/login.jsp"); 
                return;
            }
            filterChain.doFilter(request, response);
        }
    }
}

