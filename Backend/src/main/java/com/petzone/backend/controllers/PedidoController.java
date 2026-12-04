package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;
import com.petzone.backend.services.PedidoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    // CREAR PEDIDO

    @PostMapping
    @PreAuthorize("hasAuthority('compras.realizar')")
    public ResponseEntity<PedidoDTO> crear(

            Authentication authentication,

            @Valid
            @RequestBody CrearPedidoDTO datos
    ) {

        PedidoDTO pedido = pedidoService.crear(
            authentication.getName(),
            datos
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(pedido);

    }

    // LISTAR MIS PEDIDOS

    @GetMapping
    @PreAuthorize("hasAuthority('compras.ver')")
    public ResponseEntity<List<PedidoDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            pedidoService.listarPropios(
                authentication.getName()
            )

        );

    }

    // CONSULTAR PEDIDO PROPIO

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('compras.ver')")
    public ResponseEntity<PedidoDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            pedidoService.consultarPropio(
                authentication.getName(),
                id
            )

        );

    }

}