package com.gestion.proyectos.controlador;

import com.gestion.proyectos.modelo.Cliente;
import com.gestion.proyectos.repositorio.ClienteRepositorio;
import com.gestion.proyectos.servicio.CloudinaryServicio;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Permite a cualquier usuario autenticado actualizar su perfil:
 * - Nombre, teléfono, dirección
 * - Latitud y longitud (para distribuidores)
 * - Foto de referencia (Cloudinary)
 */
@Controller
@RequestMapping("/perfil")
public class PerfilControlador {

    private final ClienteRepositorio clienteRepo;
    private final CloudinaryServicio cloudinary;

    public PerfilControlador(ClienteRepositorio clienteRepo, CloudinaryServicio cloudinary) {
        this.clienteRepo = clienteRepo;
        this.cloudinary  = cloudinary;
    }

    @GetMapping
    public String verPerfil(@AuthenticationPrincipal UserDetails user, Model model) {
        clienteRepo.findByCorreo(user.getUsername()).ifPresent(c -> model.addAttribute("cliente", c));
        return "perfil";
    }

    @PostMapping("/actualizar")
    public String actualizar(@AuthenticationPrincipal UserDetails user,
                             @RequestParam String nombre,
                             @RequestParam(required = false) String telefono,
                             @RequestParam(required = false) String direccion,
                             @RequestParam(required = false) Double latitud,
                             @RequestParam(required = false) Double longitud,
                             @RequestParam(required = false) MultipartFile fotoReferencia,
                             RedirectAttributes ra) {

        Cliente cliente = clienteRepo.findByCorreo(user.getUsername()).orElse(null);
        if (cliente == null) return "redirect:/login";

        cliente.setNombre(nombre);
        if (telefono != null) cliente.setTelefono(telefono);
        if (direccion != null) cliente.setDireccion(direccion);
        if (latitud  != null) cliente.setLatitud(latitud);
        if (longitud != null) cliente.setLongitud(longitud);

        // Subir foto si se proporcionó
        if (fotoReferencia != null && !fotoReferencia.isEmpty()) {
            try {
                String url = cloudinary.subirImagen(fotoReferencia);
                cliente.setFotoReferenciaUrl(url);
            } catch (Exception e) {
                ra.addFlashAttribute("error", "No se pudo subir la foto: " + e.getMessage());
                return "redirect:/perfil";
            }
        }

        clienteRepo.save(cliente);
        ra.addFlashAttribute("ok", "Perfil actualizado correctamente");
        return "redirect:/perfil";
    }
}
