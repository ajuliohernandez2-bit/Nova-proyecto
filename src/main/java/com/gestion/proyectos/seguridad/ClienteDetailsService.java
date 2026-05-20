package com.gestion.proyectos.seguridad;

import com.gestion.proyectos.modelo.Cliente;
import com.gestion.proyectos.repositorio.ClienteRepositorio;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Spring Security carga el usuario por correo (campo username del formulario).
 * Si la cuenta está bloqueada, se lanza una excepción que Spring Security
 * transforma en un error de autenticación (mismo que credenciales incorrectas).
 */
@Service
public class ClienteDetailsService implements UserDetailsService {

    private final ClienteRepositorio clienteRepositorio;

    public ClienteDetailsService(ClienteRepositorio clienteRepositorio) {
        this.clienteRepositorio = clienteRepositorio;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Cliente cliente = clienteRepositorio.findByCorreo(correo.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + correo));

        if (cliente.isBloqueado()) {
            throw new UsernameNotFoundException("Cuenta bloqueada: " + correo);
        }

        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + cliente.getRol());

        return User.builder()
                .username(cliente.getCorreo())
                .password(cliente.getPassword())
                .authorities(Collections.singletonList(authority))
                .accountLocked(cliente.isBloqueado())
                .build();
    }
}
