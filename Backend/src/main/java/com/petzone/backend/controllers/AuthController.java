package com.petzone.backend.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.petzone.backend.dto.UsuarioSesionDTO;
import com.petzone.backend.dto.RegistroClienteDTO;
import com.petzone.backend.dto.RespuestaRegistroDTO;

import com.petzone.backend.services.AuthService;
import com.petzone.backend.services.RegistroClienteService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    private final RegistroClienteService registroClienteService;

    // OBTENER TOKEN CSRF

    @GetMapping("/csrf")
    public ResponseEntity<Void> obtenerCsrf(
            CsrfToken csrfToken
    ) {

        csrfToken.getToken();

        return ResponseEntity.noContent().build();
    }

    // REGISTRAR CLIENTE

    @PostMapping("/registro")
    public ResponseEntity<RespuestaRegistroDTO> registrarCliente(

            @Valid
            @RequestBody
            RegistroClienteDTO datos
    ) {

        RespuestaRegistroDTO respuesta =
                registroClienteService.registrar(datos);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

    // OBTENER USUARIO AUTENTICADO

    @GetMapping("/me")
    public ResponseEntity<UsuarioSesionDTO> obtenerUsuarioActual(
            Authentication authentication
    ) {

        UsuarioSesionDTO usuario =
                authService.obtenerUsuarioSesion(
                    authentication.getName()
                );

        return ResponseEntity.ok(usuario);
    }
}