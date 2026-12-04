package com.petzone.backend.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.ProductoPublicoDTO;
import com.petzone.backend.services.ProductoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    // LISTAR PRODUCTOS PUBLICOS

    @GetMapping
    public ResponseEntity<List<ProductoPublicoDTO>> listar() {

        return ResponseEntity.ok(

            productoService.listarPublicos()

        );

    }

    // CONSULTAR DETALLE DEL PRODUCTO

    @GetMapping("/{id}")
    public ResponseEntity<ProductoPublicoDTO> consultar(

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            productoService.consultarPublico(id)

        );

    }

}