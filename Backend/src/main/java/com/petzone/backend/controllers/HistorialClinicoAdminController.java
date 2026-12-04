package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;

import com.petzone.backend.services.HistorialClinicoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/historial-clinico")
@RequiredArgsConstructor
public class HistorialClinicoAdminController {

    private final HistorialClinicoService
            historialClinicoService;

    // LISTAR ATENCIONES DEL VETERINARIO

    @GetMapping
    @PreAuthorize("hasAuthority('historial_clinico.ver')")
    public ResponseEntity<List<HistorialClinicoDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            historialClinicoService.listarVeterinario(
                authentication.getName()
            )

        );

    }

    // CONSULTAR HISTORIAL POR CITA

    @GetMapping("/citas/{id}")
    @PreAuthorize("hasAuthority('historial_clinico.ver')")
    public ResponseEntity<HistorialClinicoDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            historialClinicoService.consultarPorCita(

                authentication.getName(),

                id

            )

        );

    }

    // REGISTRAR ATENCION MEDICA

    @PostMapping
    @PreAuthorize("hasAuthority('historial_clinico.crear')")
    public ResponseEntity<HistorialClinicoDTO> registrar(

            Authentication authentication,

            @Valid
            @RequestBody RegistrarHistorialClinicoDTO datos
    ) {

        HistorialClinicoDTO historial =
                historialClinicoService.registrar(

                    authentication.getName(),

                    datos

                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(historial);

    }

}