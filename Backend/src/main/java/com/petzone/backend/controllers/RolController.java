package com.petzone.backend.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.petzone.backend.dto.RolDTO;
import com.petzone.backend.services.EmpleadoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/roles")
@RequiredArgsConstructor
public class RolController {

    private final EmpleadoService empleadoService;

    @GetMapping
    @PreAuthorize("hasAuthority('roles.ver')")
    public ResponseEntity<List<RolDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            empleadoService.listarRoles(
                authentication.getName()
            )

        );

    }

}