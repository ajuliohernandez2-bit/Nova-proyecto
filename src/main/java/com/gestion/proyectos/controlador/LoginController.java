package com.gestion.proyectos.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    /** Página de inicio de sesión */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
    @GetMapping("/registro")
public String registro() {
return "registro";
}

    /** Página de acceso denegado (403) */
    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }
}
