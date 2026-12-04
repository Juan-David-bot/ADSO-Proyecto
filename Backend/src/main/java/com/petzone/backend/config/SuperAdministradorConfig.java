package com.petzone.backend.config;

import org.springframework.boot.CommandLineRunner;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.petzone.backend.entities.Usuario;
import com.petzone.backend.entities.Rol;
import com.petzone.backend.entities.UsuarioRol;

import com.petzone.backend.enums.EstadoRegistro;

import com.petzone.backend.repositories.UsuarioRepository;
import com.petzone.backend.repositories.RolRepository;
import com.petzone.backend.repositories.UsuarioRolRepository;

import lombok.RequiredArgsConstructor;

import java.util.Locale;

@Configuration
@RequiredArgsConstructor
public class SuperAdministradorConfig
        implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;

    private final RolRepository rolRepository;

    private final UsuarioRolRepository usuarioRolRepository;

    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin.enabled:false}")
    private boolean habilitado;

    @Value("${app.bootstrap.admin.nombre:}")
    private String nombre;

    @Value("${app.bootstrap.admin.apellido:}")
    private String apellido;

    @Value("${app.bootstrap.admin.correo:}")
    private String correo;

    @Value("${app.bootstrap.admin.password:}")
    private String password;

    @Override
    @Transactional
    public void run(String... args) {

        if (!habilitado) {
            return;
        }

        if (usuarioRolRepository.existsByRol_Nombre(
                "superadministrador")) {

            System.out.println(
                "[PETZONE] El superadministrador ya existe."
            );

            return;
        }

        if (nombre.isBlank()
                || apellido.isBlank()
                || correo.isBlank()
                || !correo.contains("@")
                || password.length() < 16
                || password.length() > 128) {

            throw new IllegalStateException(
                "Datos iniciales del superadministrador invalidos."
            );
        }

        String correoNormalizado = correo
                .trim()
                .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreoIgnoreCase(
                correoNormalizado)) {

            throw new IllegalStateException(
                "El correo del superadministrador ya existe."
            );
        }

        Rol rol = rolRepository
                .findByNombreAndEstado(
                    "superadministrador",
                    EstadoRegistro.activo
                )
                .orElseThrow(() ->
                    new IllegalStateException(
                        "Rol superadministrador no disponible."
                    )
                );

        Usuario usuario = new Usuario();

        usuario.setNombre(nombre.trim());

        usuario.setApellido(apellido.trim());

        usuario.setCorreo(correoNormalizado);

        usuario.setContrasena(
            passwordEncoder.encode(password)
        );

        usuario.setEstado(EstadoRegistro.activo);

        usuario.setCorreoVerificado(false);

        Usuario usuarioGuardado =
                usuarioRepository.saveAndFlush(usuario);

        UsuarioRol usuarioRol = new UsuarioRol(
            usuarioGuardado,
            rol,
            null
        );

        usuarioRolRepository.saveAndFlush(usuarioRol);

        System.out.println(
            "[PETZONE] Superadministrador creado correctamente."
        );
    }
}