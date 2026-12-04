package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.petzone.backend.dto.*;

import com.petzone.backend.services.MascotaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/mascotas")
@RequiredArgsConstructor
public class MascotaAdminController {

    private final MascotaService mascotaService;

    // LISTAR MASCOTAS

    @GetMapping
    @PreAuthorize("hasAuthority('mascotas.ver')")
    public ResponseEntity<List<MascotaDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            mascotaService.listar(
                authentication.getName()
            )

        );

    }

    // CONSULTAR MASCOTA

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('mascotas.ver')")
    public ResponseEntity<MascotaDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            mascotaService.consultar(
                authentication.getName(),
                id
            )

        );

    }

    // REGISTRAR MASCOTA

    @PostMapping
    @PreAuthorize("hasAuthority('mascotas.crear')")
    public ResponseEntity<MascotaDTO> registrar(

            Authentication authentication,

            @Valid
            @RequestBody RegistrarMascotaAdminDTO datos
    ) {

        MascotaDTO mascota =
                mascotaService.registrarAdmin(
                    authentication.getName(),
                    datos
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(mascota);

    }

    // ACTUALIZAR MASCOTA

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('mascotas.editar')")
    public ResponseEntity<MascotaDTO> actualizar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody GuardarMascotaDTO datos
    ) {

        return ResponseEntity.ok(

            mascotaService.actualizarAdmin(
                authentication.getName(),
                id,
                datos
            )

        );

    }

    // CONSULTAR HISTORIAL DE PROPIETARIOS

    @GetMapping("/{id}/propietarios")
    @PreAuthorize("hasAuthority('mascotas.ver')")
    public ResponseEntity<List<HistorialPropietarioDTO>>
            listarPropietarios(

                Authentication authentication,

                @PathVariable("id") Integer id

            ) {

        return ResponseEntity.ok(

            mascotaService.listarPropietarios(
                authentication.getName(),
                id
            )

        );

    }

    // ACTUALIZAR IMAGEN

    @PostMapping(
        value = "/{id}/imagen",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAuthority('mascotas.editar')")
    public ResponseEntity<ImagenDTO> actualizarImagen(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @RequestParam("archivo") MultipartFile archivo
    ) {

        return ResponseEntity.ok(

            mascotaService.actualizarImagenAdmin(
                authentication.getName(),
                id,
                archivo
            )

        );

    }

}