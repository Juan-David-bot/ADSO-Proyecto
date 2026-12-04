package com.petzone.backend.controllers;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;

import com.petzone.backend.services.CarritoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/carrito")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('carrito.gestionar')")
public class CarritoController {

    private final CarritoService carritoService;

    // CONSULTAR CARRITO

    @GetMapping
    public ResponseEntity<CarritoDTO> consultar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            carritoService.consultar(
                authentication.getName()
            )

        );

    }

    // AGREGAR PRODUCTO

    @PostMapping("/productos")
    public ResponseEntity<CarritoDTO> agregar(

            Authentication authentication,

            @Valid
            @RequestBody AgregarProductoCarritoDTO datos
    ) {

        return ResponseEntity.ok(

            carritoService.agregar(
                authentication.getName(),
                datos
            )

        );

    }

    // ACTUALIZAR CANTIDAD

    @PutMapping("/productos/{id}")
    public ResponseEntity<CarritoDTO> actualizar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ActualizarCantidadDTO datos
    ) {

        return ResponseEntity.ok(

            carritoService.actualizar(
                authentication.getName(),
                id,
                datos
            )

        );

    }

    // ELIMINAR PRODUCTO

    @DeleteMapping("/productos/{id}")
    public ResponseEntity<CarritoDTO> eliminar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            carritoService.eliminar(
                authentication.getName(),
                id
            )

        );

    }

    // VACIAR CARRITO

    @DeleteMapping
    public ResponseEntity<CarritoDTO> vaciar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            carritoService.vaciar(
                authentication.getName()
            )

        );

    }

}