package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;
import com.petzone.backend.services.EmpleadoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/empleados")
@RequiredArgsConstructor
public class EmpleadoController {

    private final EmpleadoService empleadoService;

    // LISTAR EMPLEADOS

    @GetMapping
    @PreAuthorize("hasAuthority('empleados.ver')")
    public ResponseEntity<List<EmpleadoDTO>> listar(
            Authentication authentication
    ) {

        return ResponseEntity.ok(

            empleadoService.listar(
                authentication.getName()
            )

        );

    }

    // CONSULTAR EMPLEADO

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('empleados.ver')")
    public ResponseEntity<EmpleadoDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            empleadoService.consultar(
                authentication.getName(),
                id
            )

        );

    }

    // REGISTRAR EMPLEADO

    @PostMapping
    @PreAuthorize("""
        hasAuthority('empleados.crear')
        and hasAuthority('usuarios.asignar_roles')
    """)
    public ResponseEntity<EmpleadoDTO> registrar(

            Authentication authentication,

            @Valid
            @RequestBody RegistrarEmpleadoDTO datos
    ) {

        EmpleadoDTO empleado = empleadoService.registrar(
            authentication.getName(),
            datos
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(empleado);

    }

    // ACTUALIZAR EMPLEADO

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('empleados.editar')")
    public ResponseEntity<EmpleadoDTO> actualizar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ActualizarEmpleadoDTO datos
    ) {

        return ResponseEntity.ok(

            empleadoService.actualizar(
                authentication.getName(),
                id,
                datos
            )

        );

    }

    // ACTIVAR O INACTIVAR EMPLEADO

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('empleados.estado')")
    public ResponseEntity<EmpleadoDTO> cambiarEstado(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody CambiarEstadoDTO datos
    ) {

        return ResponseEntity.ok(

            empleadoService.cambiarEstado(
                authentication.getName(),
                id,
                datos
            )

        );

    }

    // ACTUALIZAR ROLES

    @PutMapping("/{id}/roles")
    @PreAuthorize("""
        hasAuthority('usuarios.asignar_roles')
        and hasAuthority('empleados.editar')
    """)
    public ResponseEntity<EmpleadoDTO> actualizarRoles(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ActualizarRolesDTO datos
    ) {

        return ResponseEntity.ok(

            empleadoService.actualizarRoles(
                authentication.getName(),
                id,
                datos
            )

        );

    }

}