package com.ipm.firebase.demo.admin;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.google.firebase.FirebaseApp;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // Solo verificar para endpoints /api/admin (excepto /api/admin/set-admin y /api/admin/remove-admin para demo)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/admin/") || uri.startsWith("/api/ai/")) {
            String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            
            if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Token requerido en header Authorization: Bearer <token>\"}");
                return false;
            }

            // Verificar si Firebase está inicializado
            if (FirebaseApp.getApps().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Firebase Admin no está inicializado\"}");
                return false;
            }

            String token = authHeader.substring(7).trim();
            try {
                FirebaseToken decoded = FirebaseAuth.getInstance().verifyIdToken(token);
                
                // Verificar custom claim admin
                Boolean isAdmin = (Boolean) decoded.getClaims().get("admin");
                if (isAdmin == null || !isAdmin) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Se requieren permisos de admin. Contactá al administrador.\"}");
                    return false;
                }

                // Guardar datos del usuario en request para el controller
                request.setAttribute("firebase_token", decoded);
                request.setAttribute("user_uid", decoded.getUid());
                
                return true;

            } catch (FirebaseAuthException ex) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Token inválido: " + ex.getMessage() + "\"}");
                return false;
            }
        }

        return true;
    }
}
