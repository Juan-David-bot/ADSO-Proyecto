package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;

import com.petzone.backend.services.PagoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    // REGISTRAR PAGO

    @PostMapping
    @PreAuthorize("hasAuthority('compras.realizar')")
    public ResponseEntity<PagoDTO> registrar(

            Authentication authentication,

            @Valid
            @RequestBody RegistrarPagoDTO datos
    ) {

        PagoDTO pago = pagoService.registrar(

            authentication.getName(),

            datos

        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(pago);

    }

    // LISTAR MIS PAGOS

    @GetMapping
    @PreAuthorize("hasAuthority('compras.ver')")
    public ResponseEntity<List<PagoDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            pagoService.listarPropios(
                authentication.getName()
            )

        );

    }

    // CONSULTAR PAGO PROPIO

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('compras.ver')")
    public ResponseEntity<PagoDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            pagoService.consultarPropio(
                authentication.getName(),
                id
            )

        );

    }

}