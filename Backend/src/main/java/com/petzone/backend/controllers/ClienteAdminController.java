package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;

import com.petzone.backend.services.ClienteAdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/clientes")
@RequiredArgsConstructor
public class ClienteAdminController {

    private final ClienteAdminService clienteAdminService;

    // LISTAR CLIENTES

    @GetMapping
    @PreAuthorize("hasAuthority('clientes.ver')")
    public ResponseEntity<List<ClienteDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            clienteAdminService.listar(
                authentication.getName()
            )

        );

    }

    // CONSULTAR CLIENTE

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('clientes.ver')")
    public ResponseEntity<ClienteDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            clienteAdminService.consultar(
                authentication.getName(),
                id
            )

        );

    }

    // REGISTRAR CLIENTE

    @PostMapping
    @PreAuthorize("hasAuthority('clientes.crear')")
    public ResponseEntity<ClienteDTO> registrar(

            Authentication authentication,

            @Valid
            @RequestBody RegistrarClienteAdminDTO datos
    ) {

        ClienteDTO cliente =
                clienteAdminService.registrar(
                    authentication.getName(),
                    datos
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cliente);

    }

    // ACTUALIZAR CLIENTE

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('clientes.editar')")
    public ResponseEntity<ClienteDTO> actualizar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ActualizarClienteAdminDTO datos
    ) {

        return ResponseEntity.ok(

            clienteAdminService.actualizar(
                authentication.getName(),
                id,
                datos
            )

        );

    }

    // ACTIVAR O INACTIVAR CLIENTE

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('clientes.estado')")
    public ResponseEntity<ClienteDTO> cambiarEstado(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody CambiarEstadoDTO datos
    ) {

        return ResponseEntity.ok(

            clienteAdminService.cambiarEstado(
                authentication.getName(),
                id,
                datos
            )

        );

    }

}