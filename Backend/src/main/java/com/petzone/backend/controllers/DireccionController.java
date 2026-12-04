package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.DireccionDTO;
import com.petzone.backend.dto.GuardarDireccionDTO;

import com.petzone.backend.services.DireccionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/direcciones")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('direcciones.gestionar')")
public class DireccionController {

    private final DireccionService direccionService;

    // LISTAR DIRECCIONES

    @GetMapping
    public ResponseEntity<List<DireccionDTO>> listar(
            Authentication authentication
    ) {

        return ResponseEntity.ok(

            direccionService.listar(
                authentication.getName()
            )

        );

    }

    // CONSULTAR DIRECCION

    @GetMapping("/{id}")
    public ResponseEntity<DireccionDTO> consultar(

            Authentication authentication,

            @PathVariable Integer id
    ) {

        return ResponseEntity.ok(

            direccionService.consultar(
                authentication.getName(),
                id
            )

        );

    }

    // REGISTRAR DIRECCION

    @PostMapping
    public ResponseEntity<DireccionDTO> registrar(

            Authentication authentication,

            @Valid
            @RequestBody GuardarDireccionDTO datos
    ) {

        DireccionDTO direccion =
                direccionService.registrar(
                    authentication.getName(),
                    datos
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(direccion);

    }

    // ACTUALIZAR DIRECCION

    @PutMapping("/{id}")
    public ResponseEntity<DireccionDTO> actualizar(

            Authentication authentication,

            @PathVariable Integer id,

            @Valid
            @RequestBody GuardarDireccionDTO datos
    ) {

        return ResponseEntity.ok(

            direccionService.actualizar(
                authentication.getName(),
                id,
                datos
            )

        );

    }

    // ESTABLECER COMO PRINCIPAL

    @PatchMapping("/{id}/principal")
    public ResponseEntity<DireccionDTO> establecerPrincipal(

            Authentication authentication,

            @PathVariable Integer id
    ) {

        return ResponseEntity.ok(

            direccionService.establecerPrincipal(
                authentication.getName(),
                id
            )

        );

    }

    // ELIMINAR DIRECCION

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(

            Authentication authentication,

            @PathVariable Integer id
    ) {

        direccionService.eliminar(
            authentication.getName(),
            id
        );

        return ResponseEntity
                .noContent()
                .build();

    }

}