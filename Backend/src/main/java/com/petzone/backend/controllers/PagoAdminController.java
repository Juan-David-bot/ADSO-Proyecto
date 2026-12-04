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
@RequestMapping("/api/admin/pagos")
@RequiredArgsConstructor
public class PagoAdminController {

    private final PagoService pagoService;

    // LISTAR PAGOS

    @GetMapping
    @PreAuthorize("hasAuthority('pagos.ver')")
    public ResponseEntity<List<PagoDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            pagoService.listar(
                authentication.getName()
            )

        );

    }

    // CONSULTAR PAGO

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('pagos.ver')")
    public ResponseEntity<PagoDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            pagoService.consultar(
                authentication.getName(),
                id
            )

        );

    }

    // REGISTRAR PAGO

    @PostMapping
    @PreAuthorize("hasAuthority('pagos.registrar')")
    public ResponseEntity<PagoDTO> registrar(

            Authentication authentication,

            @Valid
            @RequestBody RegistrarPagoDTO datos
    ) {

        PagoDTO pago = pagoService.registrarAdmin(

            authentication.getName(),

            datos

        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(pago);

    }

    // CONFIRMAR PAGO PRESENCIAL

    @PatchMapping("/{id}/confirmar")
    @PreAuthorize("hasAuthority('pagos.confirmar_presencial')")
    public ResponseEntity<PagoDTO> confirmar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ConfirmarPagoDTO datos
    ) {

        return ResponseEntity.ok(

            pagoService.confirmarPresencial(

                authentication.getName(),

                id,

                datos

            )

        );

    }

    // RECHAZAR PAGO

    @PatchMapping("/{id}/rechazar")
    @PreAuthorize("hasAuthority('pagos.confirmar_presencial')")
    public ResponseEntity<PagoDTO> rechazar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ObservacionesPagoDTO datos
    ) {

        return ResponseEntity.ok(

            pagoService.rechazar(

                authentication.getName(),

                id,

                datos

            )

        );

    }

    // CONFIRMAR REEMBOLSO

    @PatchMapping("/{id}/reembolso")
    @PreAuthorize("hasAuthority('pagos.reembolsar')")
    public ResponseEntity<PagoDTO> confirmarReembolso(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ObservacionesPagoDTO datos
    ) {

        return ResponseEntity.ok(

            pagoService.confirmarReembolso(

                authentication.getName(),

                id,

                datos

            )

        );

    }

}