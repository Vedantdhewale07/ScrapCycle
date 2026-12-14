package com.scrapcycle.web;

import com.scrapcycle.model.AppUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String path = request.getRequestURI();
        if (path.equals("/") || path.equals("/login") || path.equals("/register")
                || path.startsWith("/css/") || path.startsWith("/error")) return true;

        Object value = request.getSession().getAttribute("user");
        if (!(value instanceof AppUser)) {
            response.sendRedirect("/login");
            return false;
        }
        if (path.startsWith("/admin/") && ((AppUser) value).getRole().name().equals("ADMIN") == false) {
            response.sendRedirect("/dashboard?denied");
            return false;
        }
        return true;
    }
}
