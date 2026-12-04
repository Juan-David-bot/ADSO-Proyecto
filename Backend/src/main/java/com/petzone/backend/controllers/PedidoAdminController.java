package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;

import com.petzone.backend.services.PedidoService;
import com.petzone.backend.services.PagoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/pedidos")
@RequiredArgsConstructor
public class PedidoAdminController {

    private final PedidoService pedidoService;

    private final PagoService pagoService;

    // LISTAR PEDIDOS

    @GetMapping
    @PreAuthorize("hasAuthority('pedidos.ver')")
    public ResponseEntity<List<PedidoDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            pedidoService.listar(
                authentication.getName()
            )

        );

    }

    // CONSULTAR PEDIDO

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('pedidos.ver')")
    public ResponseEntity<PedidoDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            pedidoService.consultar(
                authentication.getName(),
                id
            )

        );

    }

    // CAMBIAR ESTADO

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('pedidos.estado')")
    public ResponseEntity<PedidoDTO> cambiarEstado(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody CambiarEstadoPedidoDTO datos
    ) {

        return ResponseEntity.ok(

            pedidoService.cambiarEstado(

                authentication.getName(),

                id,

                datos

            )

        );

    }

    // CANCELAR PEDIDO

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasAuthority('pedidos.cancelar')")
    public ResponseEntity<Void> cancelar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ObservacionesPagoDTO datos
    ) {

        pagoService.cancelarPedido(

            authentication.getName(),

            id,

            datos

        );

        return ResponseEntity
                .noContent()
                .build();

    }

}