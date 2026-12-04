package com.petzone.backend.controllers;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.petzone.backend.dto.ImagenDTO;
import com.petzone.backend.services.ImagenService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class ImagenAdminController {

    private final ImagenService imagenService;

    // SUBIR IMAGEN DE PRODUCTO

    @PostMapping(
        value = "/productos/{id}/imagen",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAuthority('productos.imagenes')")
    public ResponseEntity<ImagenDTO> actualizarProducto(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @RequestParam("archivo") MultipartFile archivo
    ) {

        return ResponseEntity.ok(

            imagenService.actualizarProducto(
                authentication.getName(),
                id,
                archivo
            )

        );

    }

    // SUBIR IMAGEN DE CATEGORIA

    @PostMapping(
        value = "/categorias/{id}/imagen",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAuthority('categorias.editar')")
    public ResponseEntity<ImagenDTO> actualizarCategoria(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @RequestParam("archivo") MultipartFile archivo
    ) {

        return ResponseEntity.ok(

            imagenService.actualizarCategoria(
                authentication.getName(),
                id,
                archivo
            )

        );

    }

}