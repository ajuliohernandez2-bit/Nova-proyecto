package com.gestion.proyectos.controlador;

import com.gestion.proyectos.modelo.Categoria;
import com.gestion.proyectos.modelo.Cliente;
import com.gestion.proyectos.repositorio.CategoriaRepositorio;
import com.gestion.proyectos.repositorio.ClienteRepositorio;
import com.github.javafaker.Faker;
import jakarta.annotation.PostConstruct;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class DataSeeder {

    private final ClienteRepositorio   clienteRepositorio;
    private final PasswordEncoder      passwordEncoder;
    private final CategoriaRepositorio categoriaRepositorio;

    public DataSeeder(ClienteRepositorio clienteRepositorio,
                      PasswordEncoder passwordEncoder,
                      CategoriaRepositorio categoriaRepositorio) {
        this.clienteRepositorio   = clienteRepositorio;
        this.passwordEncoder      = passwordEncoder;
        this.categoriaRepositorio = categoriaRepositorio;
    }

    @PostConstruct
    public void crearCuentasIniciales() {
        upsertCuenta("admin@nova.com",    "admin1234",    "ADMIN",    "Administrador Nova");
        upsertCuenta("vendedor@nova.com", "vendedor1234", "VENDEDOR", "Vendedor Demo");

        // Upsert de categorías base:
        // Si ya existe por nombre → la activa (por si quedó inactiva).
        // Si no existe → la crea activa.
        upsertCategoria("Belleza",        "💄");
        upsertCategoria("Electrónica",    "📱");
        upsertCategoria("Hogar",          "🏠");
        upsertCategoria("Ropa",           "👗");
        upsertCategoria("Deportes",       "⚽");
        upsertCategoria("Farmacéutica",   "💊");
        upsertCategoria("Alimentación",   "🛒");
        upsertCategoria("Juguetes",       "🧸");
    }

    private void upsertCuenta(String correo, String password, String rol, String nombre) {
        String correoNorm = correo.trim().toLowerCase();
        Cliente c = clienteRepositorio.findByCorreo(correoNorm).orElseGet(Cliente::new);
        c.setNombre(nombre);
        c.setCorreo(correoNorm);
        c.setPassword(passwordEncoder.encode(password));
        c.setRol(rol);
        c.setBloqueado(false);
        if (c.getFechaRegistro() == null) c.setFechaRegistro(LocalDateTime.now());
        clienteRepositorio.save(c);
        System.out.println("✓ Cuenta sincronizada: " + correoNorm + " [" + rol + "]");
    }

    /**
     * Crea la categoría si no existe, o la reactiva si estaba inactiva.
     * Nunca falla por slug duplicado porque busca primero por nombre.
     */
    private void upsertCategoria(String nombre, String icono) {
        Optional<Categoria> existente = categoriaRepositorio
                .findAll()
                .stream()
                .filter(c -> nombre.equalsIgnoreCase(c.getNombre()))
                .findFirst();

        if (existente.isPresent()) {
            Categoria c = existente.get();
            boolean cambio = false;
            // Reactivar si estaba inactiva
            if (!c.isActiva()) {
                c.setActiva(true);
                cambio = true;
            }
            // Corregir ícono si falta
            if (c.getIcono() == null || c.getIcono().isBlank()) {
                c.setIcono(icono);
                cambio = true;
            }
            // Corregir slug si falta
            if (c.getSlug() == null || c.getSlug().isBlank()) {
                c.setSlug(Categoria.generarSlug(nombre));
                cambio = true;
            }
            if (cambio) {
                categoriaRepositorio.save(c);
                System.out.println("✓ Categoría actualizada: " + nombre);
            }
        } else {
            Categoria c = new Categoria();
            c.setNombre(nombre);
            String slug = Categoria.generarSlug(nombre);
            if (categoriaRepositorio.existsBySlug(slug)) {
                slug = slug + "-" + (System.currentTimeMillis() % 10000);
            }
            c.setSlug(slug);
            c.setIcono(icono);
            c.setActiva(true);
            categoriaRepositorio.save(c);
            System.out.println("✓ Categoría creada: " + nombre);
        }
    }

    /** Activa todas las categorías que estén inactivas */
    @GetMapping("/categorias/activar-todas")
    public ResponseEntity<Map<String, Object>> activarTodasCategorias() {
        List<Categoria> todas = categoriaRepositorio.findAll();
        long activadas = 0;
        for (Categoria c : todas) {
            if (!c.isActiva()) {
                c.setActiva(true);
                categoriaRepositorio.save(c);
                activadas++;
            }
        }
        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje", "Categorías activadas: " + activadas + " de " + todas.size());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/seed/clientes")
    public ResponseEntity<Map<String, Object>> seedClientes(
            @RequestParam(defaultValue = "10") int cantidad) {

        @SuppressWarnings("deprecation")
        Faker faker = new Faker(new Locale("es"));
        List<Cliente> clientes = new ArrayList<>();
        String passEncoded = passwordEncoder.encode("password123");

        for (int i = 0; i < cantidad; i++) {
            Cliente c = new Cliente();
            c.setNombre(faker.name().fullName());
            c.setCorreo(("user" + i + "_" + faker.internet().emailAddress()).toLowerCase());
            c.setPassword(passEncoded);
            c.setTelefono(faker.phoneNumber().phoneNumber());
            c.setDireccion(faker.address().fullAddress());
            c.setRol("USER");
            c.setFechaRegistro(LocalDateTime.now().minusDays(faker.number().numberBetween(1, 365)));
            c.setBloqueado(false);
            clientes.add(c);
        }

        clienteRepositorio.saveAll(clientes);

        Map<String, Object> resp = new HashMap<>();
        resp.put("mensaje",  "Clientes de prueba creados");
        resp.put("cantidad", cantidad);
        resp.put("password", "password123");
        return ResponseEntity.ok(resp);
    }
}
