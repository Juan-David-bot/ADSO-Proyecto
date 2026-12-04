package com.petzone.backend.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.HistorialClinicoDTO;

import com.petzone.backend.services.HistorialClinicoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/historial-clinico")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('historial_clinico.propio')")
public class HistorialClinicoController {

    private final HistorialClinicoService
            historialClinicoService;

    // LISTAR MIS REGISTROS CLINICOS

    @GetMapping
    public ResponseEntity<List<HistorialClinicoDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            historialClinicoService.listarPropios(
                authentication.getName()
            )

        );

    }

    // CONSULTAR HISTORIAL POR MASCOTA

    @GetMapping("/mascotas/{id}")
    public ResponseEntity<List<HistorialClinicoDTO>>
            listarPorMascota(

                Authentication authentication,

                @PathVariable("id") Integer id

            ) {

        return ResponseEntity.ok(

            historialClinicoService.listarPorMascota(

                authentication.getName(),

                id

            )

        );

    }

}