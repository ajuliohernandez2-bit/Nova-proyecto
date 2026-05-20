package com.gestion.proyectos.controlador;

import com.gestion.proyectos.modelo.CadenaDistribucion;
import com.gestion.proyectos.modelo.Cliente;
import com.gestion.proyectos.repositorio.CadenaDistribucionRepositorio;
import com.gestion.proyectos.repositorio.ClienteRepositorio;

import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Panel del distribuidor: ve sus compradores asignados en un mapa Leaflet.
 * El admin puede asignar/desasignar compradores y cambiar la zona.
 */
@Controller
@RequestMapping("/distribuidor")
public class DistribuidorControlador {

    private final CadenaDistribucionRepositorio cadenaRepo;
    private final ClienteRepositorio clienteRepo;

    public DistribuidorControlador(CadenaDistribucionRepositorio cadenaRepo,
                                   ClienteRepositorio clienteRepo) {
        this.cadenaRepo  = cadenaRepo;
        this.clienteRepo = clienteRepo;
    }

    /** Panel del distribuidor: ve su zona y sus compradores */
    @GetMapping("/panel")
    @PreAuthorize("hasAnyRole('DISTRIBUIDOR','ADMIN')")
    public String panel(@AuthenticationPrincipal UserDetails user, Model model) {
        String correo = user.getUsername();
        CadenaDistribucion cadena = cadenaRepo.findByCorreoDistribuidor(correo).orElse(null);
        model.addAttribute("cadena", cadena);

        // Compradores con geolocalización
        if (cadena != null && !cadena.getCorreosCompradores().isEmpty()) {
            List<Cliente> compradores = cadena.getCorreosCompradores().stream()
                    .map(c -> clienteRepo.findByCorreo(c).orElse(null))
                    .filter(c -> c != null)
                    .collect(Collectors.toList());
            model.addAttribute("compradores", compradores);
        }

        Cliente distribuidor = clienteRepo.findByCorreo(correo).orElse(null);
        model.addAttribute("distribuidor", distribuidor);
        return "distribuidor-panel";
    }

    /** Admin: gestión de cadenas de distribución */
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminCadenas(Model model) {
        model.addAttribute("cadenas", cadenaRepo.findAll());
        model.addAttribute("distribuidores", clienteRepo.findByRol("DISTRIBUIDOR"));
        model.addAttribute("compradores", clienteRepo.findByRol("USER"));
        return "distribuidor-admin";
    }

    /** Admin: crear o actualizar cadena */
    @PostMapping("/admin/guardar")
    @PreAuthorize("hasRole('ADMIN')")
    public String guardar(@RequestParam String correoDistribuidor,
                          @RequestParam String nombreZona,
                          @RequestParam(required = false) List<String> correosCompradores,
                          RedirectAttributes ra) {

        CadenaDistribucion cadena = cadenaRepo
                .findByCorreoDistribuidor(correoDistribuidor)
                .orElse(new CadenaDistribucion());

        cadena.setCorreoDistribuidor(correoDistribuidor);
        cadena.setNombreZona(nombreZona);
        cadena.setCorreosCompradores(correosCompradores != null ? correosCompradores : List.of());
        if (cadena.getFechaCreacion() == null) {
            cadena.setFechaCreacion(LocalDateTime.now());
        }
        cadenaRepo.save(cadena);
        ra.addFlashAttribute("ok", "Cadena guardada correctamente");
        return "redirect:/distribuidor/admin";
    }

    /** Admin: eliminar cadena */
    @PostMapping("/admin/eliminar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String eliminar(@PathVariable @NonNull String id, RedirectAttributes ra) {
        cadenaRepo.deleteById(id);
        ra.addFlashAttribute("ok", "Cadena eliminada");
        return "redirect:/distribuidor/admin";
    }
}
