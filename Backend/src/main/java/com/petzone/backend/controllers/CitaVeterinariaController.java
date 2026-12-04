package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;

import com.petzone.backend.services.CitaVeterinariaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('citas.propias')")
public class CitaVeterinariaController {

    private final CitaVeterinariaService citaService;

    // LISTAR MIS CITAS

    @GetMapping
    public ResponseEntity<List<CitaVeterinariaDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            citaService.listarPropias(
                authentication.getName()
            )

        );

    }

    // CONSULTAR CITA PROPIA

    @GetMapping("/{id}")
    public ResponseEntity<CitaVeterinariaDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            citaService.consultarPropia(
                authentication.getName(),
                id
            )

        );

    }

    // AGENDAR CITA

    @PostMapping
    public ResponseEntity<CitaVeterinariaDTO> agendar(

            Authentication authentication,

            @Valid
            @RequestBody AgendarCitaDTO datos
    ) {

        CitaVeterinariaDTO cita =
                citaService.agendar(
                    authentication.getName(),
                    datos
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cita);

    }

    // CANCELAR CITA PROPIA

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<CitaVeterinariaDTO> cancelar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody CancelarCitaDTO datos
    ) {

        return ResponseEntity.ok(

            citaService.cancelarPropia(

                authentication.getName(),

                id,

                datos

            )

        );

    }

}