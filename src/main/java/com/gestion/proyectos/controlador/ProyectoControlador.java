package com.gestion.proyectos.controlador;

import com.gestion.proyectos.modelo.Proyecto;
import com.gestion.proyectos.servicio.ProyectoServicio;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/proyectos")
public class ProyectoControlador {

    private final ProyectoServicio servicio;

    public ProyectoControlador(ProyectoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("proyectos", servicio.listar());
        model.addAttribute("proyecto", new Proyecto());
        return "proyectos";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Proyecto proyecto,
                          RedirectAttributes redir) {
        servicio.guardar(proyecto);
        redir.addFlashAttribute("exito", "Proyecto guardado.");
        return "redirect:/proyectos";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id,
                           RedirectAttributes redir) {
        servicio.eliminar(id);
        redir.addFlashAttribute("exito", "Proyecto eliminado.");
        return "redirect:/proyectos";
    }
}
