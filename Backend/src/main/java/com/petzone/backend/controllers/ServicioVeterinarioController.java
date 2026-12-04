package com.petzone.backend.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.petzone.backend.dto.ServicioVeterinarioDTO;

import com.petzone.backend.services.ServicioVeterinarioService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/servicios-veterinarios")
@RequiredArgsConstructor
public class ServicioVeterinarioController {

    private final ServicioVeterinarioService servicioService;

    // LISTAR SERVICIOS PUBLICOS

    @GetMapping
    public ResponseEntity<List<ServicioVeterinarioDTO>> listar() {

        return ResponseEntity.ok(

            servicioService.listarPublicos()

        );

    }

    // CONSULTAR SERVICIO PUBLICO

    @GetMapping("/{id}")
    public ResponseEntity<ServicioVeterinarioDTO> consultar(

            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(

            servicioService.consultarPublico(id)

        );

    }

}