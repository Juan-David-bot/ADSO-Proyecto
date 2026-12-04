package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;

import com.petzone.backend.services.InventarioService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/inventario")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService inventarioService;

    // LISTAR INVENTARIO

    @GetMapping
    @PreAuthorize("hasAuthority('inventario.ver')")
    public ResponseEntity<List<InventarioDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            inventarioService.listar(
                authentication.getName()
            )

        );

    }

    // LISTAR ALERTAS

    @GetMapping("/alertas")
    @PreAuthorize("hasAuthority('inventario.ver')")
    public ResponseEntity<List<InventarioDTO>> listarAlertas(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            inventarioService.listarAlertas(
                authentication.getName()
            )

        );

    }

    // LISTAR MOVIMIENTOS

    @GetMapping("/movimientos")
    @PreAuthorize("hasAuthority('inventario.ver')")
    public ResponseEntity<List<MovimientoInventarioDTO>>
            listarMovimientos(

                Authentication authentication

            ) {

        return ResponseEntity.ok(

            inventarioService.listarMovimientos(
                authentication.getName()
            )

        );

    }

    // CONSULTAR MOVIMIENTO

    @GetMapping("/movimientos/{id}")
    @PreAuthorize("hasAuthority('inventario.ver')")
    public ResponseEntity<MovimientoInventarioDTO>
            consultarMovimiento(

                Authentication authentication,

                @PathVariable("id") Integer id

            ) {

        return ResponseEntity.ok(

            inventarioService.consultarMovimiento(
                authentication.getName(),
                id
            )

        );

    }

    // REGISTRAR ENTRADA

    @PostMapping("/entradas")
    @PreAuthorize("hasAuthority('inventario.entrada')")
    public ResponseEntity<MovimientoInventarioDTO>
            registrarEntrada(

                Authentication authentication,

                @Valid
                @RequestBody RegistrarMovimientoDTO datos

            ) {

        MovimientoInventarioDTO movimiento =
                inventarioService.registrarEntrada(
                    authentication.getName(),
                    datos
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(movimiento);

    }

    // REGISTRAR SALIDA

    @PostMapping("/salidas")
    @PreAuthorize("hasAuthority('inventario.salida')")
    public ResponseEntity<MovimientoInventarioDTO>
            registrarSalida(

                Authentication authentication,

                @Valid
                @RequestBody RegistrarMovimientoDTO datos

            ) {

        MovimientoInventarioDTO movimiento =
                inventarioService.registrarSalida(
                    authentication.getName(),
                    datos
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(movimiento);

    }

}