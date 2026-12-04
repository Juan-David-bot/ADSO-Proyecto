package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;

import com.petzone.backend.services.ServicioVeterinarioService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/servicios-veterinarios")
@RequiredArgsConstructor
public class ServicioVeterinarioAdminController {

    private final ServicioVeterinarioService servicioService;

    // LISTAR SERVICIOS

    @GetMapping
    @PreAuthorize("hasAuthority('servicios.ver')")
    public ResponseEntity<List<ServicioVeterinarioDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            servicioService.listar(
                authentication.getName()
            )

        );

    }

    // REGISTRAR SERVICIO

    @PostMapping
    @PreAuthorize("hasAuthority('servicios.gestionar')")
    public ResponseEntity<ServicioVeterinarioDTO> registrar(

            Authentication authentication,

            @Valid
            @RequestBody GuardarServicioVeterinarioDTO datos
    ) {

        ServicioVeterinarioDTO servicio =
                servicioService.registrar(

                    authentication.getName(),

                    datos

                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(servicio);

    }

    // ACTUALIZAR SERVICIO

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('servicios.gestionar')")
    public ResponseEntity<ServicioVeterinarioDTO> actualizar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody GuardarServicioVeterinarioDTO datos
    ) {

        return ResponseEntity.ok(

            servicioService.actualizar(

                authentication.getName(),

                id,

                datos

            )

        );

    }

    // ACTIVAR O INACTIVAR SERVICIO

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('servicios.gestionar')")
    public ResponseEntity<ServicioVeterinarioDTO> cambiarEstado(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody CambiarEstadoDTO datos
    ) {

        return ResponseEntity.ok(

            servicioService.cambiarEstado(

                authentication.getName(),

                id,

                datos

            )

        );

    }

}