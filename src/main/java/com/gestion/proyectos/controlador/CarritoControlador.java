package com.gestion.proyectos.controlador;

import com.gestion.proyectos.modelo.Pedido;
import com.gestion.proyectos.repositorio.ClienteRepositorio;
import com.gestion.proyectos.servicio.PedidoServicio;
import org.springframework.lang.NonNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

/**
 * Controlador del carrito.
 * El "carrito" es simplemente el Pedido con estado PENDIENTE del cliente.
 * No existe colección "carritos" en MongoDB.
 */
@Controller
@RequestMapping("/carrito")
public class CarritoControlador {

    private final PedidoServicio     pedidoServicio;
    private final ClienteRepositorio clienteRepositorio;

    public CarritoControlador(PedidoServicio pedidoServicio,
                              ClienteRepositorio clienteRepositorio) {
        this.pedidoServicio    = pedidoServicio;
        this.clienteRepositorio = clienteRepositorio;
    }

    @GetMapping
    public String verCarrito(@AuthenticationPrincipal UserDetails user, Model model) {
        Pedido     pedido = pedidoServicio.obtenerOCrear(user.getUsername());
        BigDecimal total  = pedidoServicio.calcularTotal(pedido);

        model.addAttribute("carrito", pedido);   // la vista usa carrito.lineas
        model.addAttribute("total",   total);

        clienteRepositorio.findByCorreo(user.getUsername()).ifPresent(cliente -> {
            model.addAttribute("clienteNombre",    cliente.getNombre());
            model.addAttribute("clienteDireccion", cliente.getDireccion());
            model.addAttribute("clienteTelefono",  cliente.getTelefono());
        });

        return "carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@AuthenticationPrincipal UserDetails user,
                          @RequestParam @NonNull String idProducto,
                          @RequestParam(defaultValue = "1") int cantidad,
                          RedirectAttributes redir) {

        String error = pedidoServicio.agregar(user.getUsername(), idProducto, cantidad);
        if (error != null) redir.addFlashAttribute("error", error);
        else               redir.addFlashAttribute("exito", "Producto agregado al carrito.");
        return "redirect:/carrito";
    }

    @PostMapping("/cantidad")
    public String actualizarCantidad(@AuthenticationPrincipal UserDetails user,
                                     @RequestParam @NonNull String idProducto,
                                     @RequestParam int cantidad,
                                     RedirectAttributes redir) {

        String error = pedidoServicio.actualizarCantidad(user.getUsername(), idProducto, cantidad);
        if (error != null) redir.addFlashAttribute("error", error);
        return "redirect:/carrito";
    }

    @PostMapping("/eliminar")
    public String eliminar(@AuthenticationPrincipal UserDetails user,
                           @RequestParam String idProducto,
                           RedirectAttributes redir) {

        pedidoServicio.eliminar(user.getUsername(), idProducto);
        redir.addFlashAttribute("exito", "Producto eliminado del carrito.");
        return "redirect:/carrito";
    }

    @PostMapping("/vaciar")
    public String vaciar(@AuthenticationPrincipal UserDetails user,
                         RedirectAttributes redir) {

        pedidoServicio.vaciar(user.getUsername());
        redir.addFlashAttribute("exito", "Carrito vaciado.");
        return "redirect:/carrito";
    }
}
