package com.petzone.backend.services;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AlmacenamientoService {

    private final Path directorioRaiz;

    private static final long TAMANO_MAXIMO =
            5L * 1024 * 1024;

    private static final int DIMENSION_MAXIMA = 4096;

    private static final Set<String> CARPETAS = Set.of(
        "productos",
        "categorias",
        "mascotas",
        "adopciones"
    );

    public AlmacenamientoService(
            @Value("${app.storage.location:uploads}")
            String ubicacion
    ) {

        this.directorioRaiz = Path.of(ubicacion)
                .toAbsolutePath()
                .normalize();

    }

    // GUARDAR IMAGEN

    public String guardar(
            MultipartFile archivo,
            String carpeta
    ) {

        validarCarpeta(carpeta);

        if (archivo == null || archivo.isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes seleccionar una imagen"
            );

        }

        if (archivo.getSize() > TAMANO_MAXIMO) {

            throw new ResponseStatusException(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "La imagen no puede superar los 5 MB"
            );

        }

        Path destino = null;

        try (
            ImageInputStream entrada =
                ImageIO.createImageInputStream(
                    archivo.getInputStream()
                )
        ) {

            if (entrada == null) {

                throw imagenInvalida();

            }

            Iterator<ImageReader> lectores =
                    ImageIO.getImageReaders(entrada);

            if (!lectores.hasNext()) {

                throw imagenInvalida();

            }

            ImageReader lector = lectores.next();

            BufferedImage imagen;

            String extension;

            try {

                lector.setInput(entrada, true, true);

                String formato = lector.getFormatName();

                if (formato.equalsIgnoreCase("JPEG")) {

                    extension = "jpg";

                } else if (formato.equalsIgnoreCase("PNG")) {

                    extension = "png";

                } else {

                    throw imagenInvalida();

                }

                int ancho = lector.getWidth(0);

                int alto = lector.getHeight(0);

                if (
                    ancho <= 0 ||
                    alto <= 0 ||
                    ancho > DIMENSION_MAXIMA ||
                    alto > DIMENSION_MAXIMA
                ) {

                    throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La imagen no puede superar 4096 x 4096 pixeles"
                    );

                }

                imagen = lector.read(0);

            } finally {

                lector.dispose();

            }

            // VOLVER A CODIFICAR LA IMAGEN

            ByteArrayOutputStream salida =
                    new ByteArrayOutputStream();

            boolean procesada = ImageIO.write(
                imagen,
                extension,
                salida
            );

            if (!procesada) {

                throw imagenInvalida();

            }

            if (salida.size() > TAMANO_MAXIMO) {

                throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "La imagen procesada supera los 5 MB"
                );

            }

            // CREAR CARPETA

            Path directorio = directorioRaiz
                    .resolve(carpeta)
                    .normalize();

            Files.createDirectories(directorio);

            // GENERAR NOMBRE UNICO

            String nombre = UUID.randomUUID()
                    + "." + extension;

            destino = directorio
                    .resolve(nombre)
                    .normalize();

            if (!destino.startsWith(directorio)) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ruta de almacenamiento no valida"
                );

            }

            // ALMACENAR ARCHIVO

            Files.write(
                destino,
                salida.toByteArray(),
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE
            );

            return "/api/imagenes/"
                    + carpeta
                    + "/"
                    + nombre;

        } catch (IOException exception) {

            if (destino != null) {

                try {

                    Files.deleteIfExists(destino);

                } catch (IOException ignorada) {
                }

            }

            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No fue posible procesar o almacenar la imagen",
                exception
            );

        }

    }

    // CONSULTAR IMAGEN

    public Resource cargar(
            String carpeta,
            String nombre
    ) {

        validarCarpeta(carpeta);

        if (
            nombre == null ||
            !nombre.matches(
                "^[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-"
                + "[a-f0-9]{4}-[a-f0-9]{12}\\.(jpg|png)$"
            )
        ) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Imagen no encontrada"
            );

        }

        try {

            Path directorio = directorioRaiz
                    .resolve(carpeta)
                    .normalize();

            Path archivo = directorio
                    .resolve(nombre)
                    .normalize();

            if (
                !archivo.startsWith(directorio) ||
                !Files.isRegularFile(archivo) ||
                !Files.isReadable(archivo) ||
                Files.isSymbolicLink(archivo)
            ) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Imagen no encontrada"
                );

            }

            Resource recurso =
                    new UrlResource(archivo.toUri());

            return recurso;

        } catch (IOException exception) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Imagen no encontrada"
            );

        }

    }

    // VALIDAR CARPETA

    private void validarCarpeta(String carpeta) {

        if (
            carpeta == null ||
            !CARPETAS.contains(carpeta)
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Carpeta de almacenamiento no valida"
            );

        }

    }

    // ERROR DE FORMATO

    private ResponseStatusException imagenInvalida() {

        return new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Solo se permiten imagenes JPG, JPEG y PNG validas"
        );

    }

}