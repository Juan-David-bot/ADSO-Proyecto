package com.petzone.backend.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.FavoritoDTO;

import com.petzone.backend.services.FavoritoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/favoritos")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('favoritos.gestionar')")
public class FavoritoController {

    private final FavoritoService favoritoService;

    // LISTAR FAVORITOS

    @GetMapping
    public ResponseEntity<List<FavoritoDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            favoritoService.listar(
                authentication.getName()
            )

        );

    }

    // AGREGAR FAVORITO

    @PostMapping("/{id}")
    public ResponseEntity<List<FavoritoDTO>> agregar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            favoritoService.agregar(
                authentication.getName(),
                id
            )

        );

    }

    // ELIMINAR FAVORITO

    @DeleteMapping("/{id}")
    public ResponseEntity<List<FavoritoDTO>> eliminar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            favoritoService.eliminar(
                authentication.getName(),
                id
            )

        );

    }

}