package com.gestion.proyectos.seguridad;

import com.gestion.proyectos.modelo.Cliente;
import com.gestion.proyectos.repositorio.ClienteRepositorio;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Se ejecuta después de un login exitoso con Google o GitHub.
 * Si el usuario no existe en MongoDB, lo crea con rol USER.
 * Si existe, actualiza ultimoAcceso.
 */
@Component
public class OAuthLoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final ClienteRepositorio clienteRepositorio;

    public OAuthLoginSuccessHandler(ClienteRepositorio clienteRepositorio) {
        super("/");
        this.clienteRepositorio = clienteRepositorio;
    }

    @SuppressWarnings("null")
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();

        // Detectar proveedor desde el request URI
        String uri = request.getRequestURI(); // e.g. /login/oauth2/code/google
        String proveedor = uri.contains("github") ? "github" : "google";

        // Obtener correo y nombre del proveedor
        String correo;
        String nombre;

        if ("github".equals(proveedor)) {
            // GitHub puede no tener email público; usamos login como fallback
            Object emailAttr = oauthUser.getAttribute("email");
            correo = emailAttr != null ? emailAttr.toString()
                     : oauthUser.getAttribute("login") + "@github.oauth";
            Object nameAttr = oauthUser.getAttribute("name");
            nombre = nameAttr != null ? nameAttr.toString()
                     : oauthUser.getAttribute("login").toString();
        } else {
            correo = oauthUser.getAttribute("email");
            nombre = oauthUser.getAttribute("name");
        }

        correo = correo.trim().toLowerCase();
        String oauthId = oauthUser.getName(); // sub (Google) o login (GitHub)1|

        // Buscar o crear el cliente
        Cliente cliente = clienteRepositorio.findByCorreo(correo).orElse(null);

        if (cliente == null) {
            cliente = new Cliente();
            cliente.setCorreo(correo);
            cliente.setNombre(nombre != null ? nombre : correo);
            cliente.setRol("USER");
            cliente.setOauthProveedor(proveedor);
            cliente.setOauthId(oauthId);
            cliente.setFechaRegistro(LocalDateTime.now());
            cliente.setPassword(""); // sin contraseña local
        }

        cliente.setUltimoAcceso(LocalDateTime.now());
        clienteRepositorio.save(cliente);

        // Redirigir según rol
        String rol = cliente.getRol();
        String redirectUrl = switch (rol) {
            case "ADMIN"        -> "/admin";
            case "VENDEDOR"     -> "/productos";
            case "DISTRIBUIDOR" -> "/distribuidor/panel";
            default             -> "/";
        };
        response.sendRedirect(redirectUrl);
    }
}
