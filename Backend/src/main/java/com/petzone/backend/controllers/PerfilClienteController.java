package com.petzone.backend.controllers;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.petzone.backend.dto.PerfilClienteDTO;
import com.petzone.backend.dto.ActualizarPerfilDTO;

import com.petzone.backend.services.PerfilClienteService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth/perfil")
@RequiredArgsConstructor
public class PerfilClienteController {

    private final PerfilClienteService perfilClienteService;

    // CONSULTAR PERFIL

    @GetMapping
    @PreAuthorize("hasAuthority('perfil.ver')")
    public ResponseEntity<PerfilClienteDTO> obtenerPerfil(
            Authentication authentication
    ) {

        PerfilClienteDTO perfil =
                perfilClienteService.obtenerPerfil(
                    authentication.getName()
                );

        return ResponseEntity.ok(perfil);

    }

    // ACTUALIZAR PERFIL

    @PutMapping
    @PreAuthorize("hasAuthority('perfil.editar')")
    public ResponseEntity<PerfilClienteDTO> actualizarPerfil(

            Authentication authentication,

            @Valid
            @RequestBody
            ActualizarPerfilDTO datos
    ) {

        PerfilClienteDTO perfil =
                perfilClienteService.actualizarPerfil(
                    authentication.getName(),
                    datos
                );

        return ResponseEntity.ok(perfil);

    }

}