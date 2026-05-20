package com.gestion.proyectos.seguridad;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Redirige al usuario según su rol después del login con formulario.
 * - ADMIN      → /admin
 * - VENDEDOR   → /productos
 * - DISTRIBUIDOR → /distribuidor/panel
 * - USER       → /
 */
@Component
public class FormLoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String redirectUrl = determineTargetUrl(authentication);
        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }

    private String determineTargetUrl(Authentication authentication) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String role = authority.getAuthority();
            switch (role) {
                case "ROLE_ADMIN"        -> { return "/admin"; }
                case "ROLE_VENDEDOR"     -> { return "/productos"; }
                case "ROLE_DISTRIBUIDOR" -> { return "/distribuidor/panel"; }
            }
        }
        return "/"; // USER u otros
    }
}
