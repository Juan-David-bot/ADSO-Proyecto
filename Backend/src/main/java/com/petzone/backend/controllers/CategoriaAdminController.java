package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;
import com.petzone.backend.services.CategoriaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/categorias")
@RequiredArgsConstructor
public class CategoriaAdminController {

    private final CategoriaService categoriaService;

    // LISTAR CATEGORIAS

    @GetMapping
    @PreAuthorize("hasAuthority('categorias.ver')")
    public ResponseEntity<List<CategoriaDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            categoriaService.listar(
                authentication.getName()
            )

        );

    }

    // CONSULTAR CATEGORIA

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('categorias.ver')")
    public ResponseEntity<CategoriaDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            categoriaService.consultar(
                authentication.getName(),
                id
            )

        );

    }

    // REGISTRAR CATEGORIA

    @PostMapping
    @PreAuthorize("hasAuthority('categorias.crear')")
    public ResponseEntity<CategoriaDTO> registrar(

            Authentication authentication,

            @Valid
            @RequestBody GuardarCategoriaDTO datos
    ) {

        CategoriaDTO categoria =
                categoriaService.registrar(
                    authentication.getName(),
                    datos
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(categoria);

    }

    // ACTUALIZAR CATEGORIA

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('categorias.editar')")
    public ResponseEntity<CategoriaDTO> actualizar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody GuardarCategoriaDTO datos
    ) {

        return ResponseEntity.ok(

            categoriaService.actualizar(
                authentication.getName(),
                id,
                datos
            )

        );

    }

    // ACTIVAR O INACTIVAR

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('categorias.estado')")
    public ResponseEntity<CategoriaDTO> cambiarEstado(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody CambiarEstadoDTO datos
    ) {

        return ResponseEntity.ok(

            categoriaService.cambiarEstado(
                authentication.getName(),
                id,
                datos
            )

        );

    }

}