package com.gestion.proyectos.servicio;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * Servicio para subir y eliminar imágenes en Cloudinary.
 * Las credenciales se leen desde application.properties.
 */
@Service
public class CloudinaryServicio {

    private final Cloudinary cloudinary;

    public CloudinaryServicio(
            @Value("${cloudinary.cloud-name}") String cloudName,
            @Value("${cloudinary.api-key}")    String apiKey,
            @Value("${cloudinary.api-secret}") String apiSecret) {

        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
            "cloud_name", cloudName,
            "api_key",    apiKey,
            "api_secret", apiSecret,
            "secure",     true
        ));
    }

    /**
     * Sube un archivo de imagen a Cloudinary y devuelve la URL segura (HTTPS).
     * Las imágenes se guardan en la carpeta "nova-tienda/productos".
     */
    public String subirImagen(MultipartFile archivo) throws IOException {
        @SuppressWarnings("unchecked")
        Map<String, Object> resultado = cloudinary.uploader().upload(
            archivo.getBytes(),
            ObjectUtils.asMap(
                "folder",         "nova-tienda/productos",
                "resource_type",  "image",
                "transformation", "f_auto,q_auto,w_800,c_limit"
            )
        );
        return (String) resultado.get("secure_url");
    }

    /**
     * Elimina una imagen de Cloudinary dado su public_id.
     * El public_id se extrae de la URL: la parte entre la carpeta y la extensión.
     */
    public void eliminarImagen(String urlImagen) {
        if (urlImagen == null || urlImagen.isBlank()) return;
        try {
            // Extraer public_id desde la URL de Cloudinary
            // Ejemplo URL: https://res.cloudinary.com/demo/image/upload/v123/nova-tienda/productos/abc123.jpg
            // Public ID:   nova-tienda/productos/abc123
            String sinExtension = urlImagen.substring(0, urlImagen.lastIndexOf('.'));
            String publicId = sinExtension.substring(sinExtension.indexOf("/upload/") + 8);
            // Quitar el prefijo de versión si existe (v1234567/)
            if (publicId.matches("v\\d+/.*")) {
                publicId = publicId.substring(publicId.indexOf('/') + 1);
            }
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (Exception e) {
            // Log pero no lanzar — la imagen no crítica si falla el borrado
            System.err.println("No se pudo eliminar imagen de Cloudinary: " + e.getMessage());
        }
    }
}
