package org.example.bt10.Interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.bt10.Entities.User;
import org.springframework.web.servlet.HandlerInterceptor;

public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedUser") == null) {
            response.sendRedirect("/auth/login");
            return false;
        }

        User user = (User) session.getAttribute("loggedUser");
        String uri = request.getRequestURI();

        // Rule: admin mới được vào /admin/**
        if (uri.startsWith("/admin") && !"ADMIN".equals(user.getRole())) {
            response.sendRedirect("/auth/login");
            return false;
        }

        // Rule: user mới được vào /user/**
        if (uri.startsWith("/user") && !"USER".equals(user.getRole())) {
            response.sendRedirect("/auth/login");
            return false;
        }

        return true;
    }
}
