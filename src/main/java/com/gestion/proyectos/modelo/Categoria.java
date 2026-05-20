package com.gestion.proyectos.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Categoría de producto.
 *
 * Mejoras respecto a la versión anterior:
 * - Campo {@code slug} indexado para filtrado limpio en URLs (/productos?cat=electronica).
 * - Método {@code generarSlug()} para derivar el slug desde el nombre automáticamente.
 * - Campo {@code icono} opcional (emoji o clase CSS) para renderizado en la UI.
 * - Campo {@code activa} para ocultar categorías sin eliminarlas.
 */
@Document(collection = "categorias")
public class Categoria {

    @Id
    private String id;

    private String nombre;

    private String descripcion;

    /**
     * Identificador URL-safe, único. Ej: "electronica", "ropa-deportiva".
     * Se genera automáticamente desde el nombre si no se provee.
     */
    @Indexed(unique = true, sparse = true)
    private String slug;

    /**
     * Emoji o clase de ícono para mostrar en la UI. Ej: "📱", "👗".
     * Opcional.
     */
    private String icono;

    /** Si false, la categoría no aparece en el catálogo público. */
    private boolean activa = true;

    // ── Getters / Setters ────────────────────────────────────────────────────

    public String getId()          { return id; }
    public void   setId(String id) { this.id = id; }

    public String getNombre()            { return nombre; }
    public void   setNombre(String nombre) {
        this.nombre = nombre;
        // Auto-generar slug si no está definido
        if (this.slug == null || this.slug.isBlank()) {
            this.slug = generarSlug(nombre);
        }
    }

    public String getDescripcion()               { return descripcion; }
    public void   setDescripcion(String d)       { this.descripcion = d; }

    public String getSlug()              { return slug; }
    public void   setSlug(String slug)   { this.slug = slug; }

    public String getIcono()             { return icono; }
    public void   setIcono(String icono) { this.icono = icono; }

    public boolean isActiva()            { return activa; }
    public void    setActiva(boolean a)  { this.activa = a; }

    // ── Helper ───────────────────────────────────────────────────────────────

    /**
     * Genera un slug URL-safe desde un nombre.
     * Ej: "Ropa Deportiva" → "ropa-deportiva"
     */
    public static String generarSlug(String nombre) {
        if (nombre == null) return "";
        return nombre.trim()
                .toLowerCase()
                .replaceAll("[áàäâ]", "a")
                .replaceAll("[éèëê]", "e")
                .replaceAll("[íìïî]", "i")
                .replaceAll("[óòöô]", "o")
                .replaceAll("[úùüû]", "u")
                .replaceAll("[ñ]",    "n")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }
}
