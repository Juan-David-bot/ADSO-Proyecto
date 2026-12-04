package com.petzone.backend.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.*;
import com.petzone.backend.services.ProductoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/productos")
@RequiredArgsConstructor
public class ProductoAdminController {

    private final ProductoService productoService;

    // LISTAR PRODUCTOS

    @GetMapping
    @PreAuthorize("hasAuthority('productos.ver')")
    public ResponseEntity<List<ProductoDTO>> listar(

            Authentication authentication
    ) {

        return ResponseEntity.ok(

            productoService.listar(
                authentication.getName()
            )

        );

    }

    // CONSULTAR PRODUCTO

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('productos.ver')")
    public ResponseEntity<ProductoDTO> consultar(

            Authentication authentication,

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            productoService.consultar(
                authentication.getName(),
                id
            )

        );

    }

    // REGISTRAR PRODUCTO

    @PostMapping
    @PreAuthorize("""
        hasAuthority('productos.crear')
        and hasAuthority('productos.precios')
        and hasAuthority('productos.costos')
    """)
    public ResponseEntity<ProductoDTO> registrar(

            Authentication authentication,

            @Valid
            @RequestBody RegistrarProductoDTO datos
    ) {

        ProductoDTO producto =
                productoService.registrar(
                    authentication.getName(),
                    datos
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(producto);

    }

    // ACTUALIZAR PRODUCTO

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('productos.editar')")
    public ResponseEntity<ProductoDTO> actualizar(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ActualizarProductoDTO datos
    ) {

        return ResponseEntity.ok(

            productoService.actualizar(
                authentication.getName(),
                id,
                datos
            )

        );

    }

    // ACTUALIZAR PRECIO

    @PatchMapping("/{id}/precio")
    @PreAuthorize("hasAuthority('productos.precios')")
    public ResponseEntity<ProductoDTO> actualizarPrecio(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ActualizarPrecioDTO datos
    ) {

        return ResponseEntity.ok(

            productoService.actualizarPrecio(
                authentication.getName(),
                id,
                datos
            )

        );

    }

    // ACTUALIZAR COSTO

    @PatchMapping("/{id}/costo")
    @PreAuthorize("hasAuthority('productos.costos')")
    public ResponseEntity<ProductoDTO> actualizarCosto(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody ActualizarCostoDTO datos
    ) {

        return ResponseEntity.ok(

            productoService.actualizarCosto(
                authentication.getName(),
                id,
                datos
            )

        );

    }

    // ACTIVAR O INACTIVAR PRODUCTO

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('productos.estado')")
    public ResponseEntity<ProductoDTO> cambiarEstado(

            Authentication authentication,

            @PathVariable("id") Integer id,

            @Valid
            @RequestBody CambiarEstadoDTO datos
    ) {

        return ResponseEntity.ok(

            productoService.cambiarEstado(
                authentication.getName(),
                id,
                datos
            )

        );

    }

}