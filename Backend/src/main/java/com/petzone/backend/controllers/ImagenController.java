package com.petzone.backend.controllers;

import org.springframework.core.io.Resource;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.petzone.backend.services.AlmacenamientoService;
import com.petzone.backend.services.MascotaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/imagenes")
@RequiredArgsConstructor
public class ImagenController {

    private final AlmacenamientoService almacenamientoService;

    private final MascotaService mascotaService;

    @GetMapping("/{carpeta}/{nombre}")
    public ResponseEntity<Resource> consultar(

            Authentication authentication,

            @PathVariable("carpeta") String carpeta,

            @PathVariable("nombre") String nombre
    ) {

        boolean privada = carpeta.equals("mascotas");

        if (privada) {

            // VERIFICAR SESION

            if (
                authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken
            ) {

                throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Debes iniciar sesion"
                );

            }

            // VERIFICAR PROPIEDAD O PERMISO

            mascotaService.verificarAccesoImagen(
                authentication.getName(),
                nombre
            );

        } else if (

            !carpeta.equals("productos") &&
            !carpeta.equals("categorias")

        ) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Imagen no encontrada"
            );

        }

        // CARGAR IMAGEN

        Resource imagen = almacenamientoService.cargar(
            carpeta,
            nombre
        );

        MediaType tipoContenido =
                nombre.endsWith(".png")
                    ? MediaType.IMAGE_PNG
                    : MediaType.IMAGE_JPEG;

        return ResponseEntity.ok()

                .contentType(tipoContenido)

                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline"
                )

                .header(
                    HttpHeaders.CACHE_CONTROL,
                    privada
                        ? "private, no-store"
                        : "public, max-age=3600"
                )

                .header(
                    "X-Content-Type-Options",
                    "nosniff"
                )

                .body(imagen);

    }

}