package com.tienda.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Servicio para subir imágenes a la nube y obtener su URL.
 *
 * IMPORTANTE: el nombre de la clase y el método uploadImage(archivo, carpeta, id)
 * son los mismos que usa el código de la clase (FirebaseStorageService), para que
 * CategoriaService, ProductoService y las semanas siguientes funcionen sin cambios.
 * La diferencia es que por dentro sube las imágenes a Cloudinary (plan gratuito,
 * sin tarjeta) en lugar de Firebase Storage.
 */
@Service
public class FirebaseStorageService {

    private static final Set<String> EXTENSIONES = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");
    private static final Pattern SECURE_URL = Pattern.compile("\"secure_url\"\\s*:\\s*\"([^\"]+)\"");

    private final String cloudName;
    private final String apiKey;
    private final String apiSecret;
    private final String carpetaRaiz;
    private final String apiUrl;
    private final HttpClient http = HttpClient.newHttpClient();

    public FirebaseStorageService(
            @Value("${cloudinary.cloud-name}") String cloudName,
            @Value("${cloudinary.api-key}") String apiKey,
            @Value("${cloudinary.api-secret}") String apiSecret,
            @Value("${cloudinary.folder:techshop}") String carpetaRaiz,
            @Value("${cloudinary.api-url:https://api.cloudinary.com/v1_1}") String apiUrl) {
        this.cloudName = cloudName;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.carpetaRaiz = carpetaRaiz;
        this.apiUrl = apiUrl;
    }

    /**
     * Sube una imagen y devuelve la URL pública (https) con la que se muestra.
     * Misma firma que el método original: uploadImage(archivo, "categoria", id)
     */
    public String uploadImage(MultipartFile localFile, String folder, Integer id) throws IOException {
        String original = localFile.getOriginalFilename();
        String extension = "";
        if (original != null && original.contains(".")) {
            extension = original.substring(original.lastIndexOf(".")).toLowerCase(Locale.ROOT);
        }
        if (!EXTENSIONES.contains(extension)) {
            throw new IOException("Tipo de archivo no permitido: " + extension);
        }

        String publicId = "img" + String.format("%014d", id);
        String carpeta = carpetaRaiz + "/" + folder;
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);

        // Parámetros firmados: orden alfabético, name=value unidos con &, más el secreto, SHA-1
        Map<String, String> firmados = new TreeMap<>();
        firmados.put("folder", carpeta);
        firmados.put("overwrite", "true");
        firmados.put("public_id", publicId);
        firmados.put("timestamp", timestamp);
        StringBuilder aFirmar = new StringBuilder();
        for (Map.Entry<String, String> e : firmados.entrySet()) {
            if (aFirmar.length() > 0) {
                aFirmar.append('&');
            }
            aFirmar.append(e.getKey()).append('=').append(e.getValue());
        }
        String firma = sha1Hex(aFirmar + apiSecret);

        // Cuerpo multipart/form-data
        String limite = "----tienda" + UUID.randomUUID();
        ByteArrayOutputStream cuerpo = new ByteArrayOutputStream();
        for (Map.Entry<String, String> e : firmados.entrySet()) {
            campo(cuerpo, limite, e.getKey(), e.getValue());
        }
        campo(cuerpo, limite, "api_key", apiKey);
        campo(cuerpo, limite, "signature", firma);
        archivo(cuerpo, limite, "file", publicId + extension, localFile.getBytes());
        cuerpo.write(("--" + limite + "--\r\n").getBytes(StandardCharsets.UTF_8));

        HttpRequest peticion = HttpRequest.newBuilder(URI.create(apiUrl + "/" + cloudName + "/image/upload"))
                .header("Content-Type", "multipart/form-data; boundary=" + limite)
                .POST(HttpRequest.BodyPublishers.ofByteArray(cuerpo.toByteArray()))
                .build();
        HttpResponse<String> respuesta;
        try {
            respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException("Subida interrumpida", ex);
        }
        if (respuesta.statusCode() != 200) {
            throw new IOException("Cloudinary respondió " + respuesta.statusCode() + ": " + respuesta.body());
        }
        Matcher m = SECURE_URL.matcher(respuesta.body());
        if (!m.find()) {
            throw new IOException("Respuesta inesperada de Cloudinary: " + respuesta.body());
        }
        return m.group(1).replace("\\/", "/");
    }

    private static void campo(ByteArrayOutputStream out, String limite, String nombre, String valor) throws IOException {
        out.write(("--" + limite + "\r\nContent-Disposition: form-data; name=\"" + nombre + "\"\r\n\r\n"
                + valor + "\r\n").getBytes(StandardCharsets.UTF_8));
    }

    private static void archivo(ByteArrayOutputStream out, String limite, String nombre, String nombreArchivo, byte[] datos)
            throws IOException {
        out.write(("--" + limite + "\r\nContent-Disposition: form-data; name=\"" + nombre + "\"; filename=\""
                + nombreArchivo + "\"\r\nContent-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        out.write(datos);
        out.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }

    private static String sha1Hex(String texto) throws IOException {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-1").digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }
}
