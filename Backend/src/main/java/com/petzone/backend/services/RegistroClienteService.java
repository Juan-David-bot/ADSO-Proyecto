package com.petzone.backend.services;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.petzone.backend.dto.RegistroClienteDTO;
import com.petzone.backend.dto.RespuestaRegistroDTO;

import com.petzone.backend.entities.Usuario;
import com.petzone.backend.entities.Cliente;
import com.petzone.backend.entities.Rol;
import com.petzone.backend.entities.UsuarioRol;

import com.petzone.backend.enums.EstadoRegistro;

import com.petzone.backend.exceptions.CorreoRegistradoException;

import com.petzone.backend.repositories.UsuarioRepository;
import com.petzone.backend.repositories.ClienteRepository;
import com.petzone.backend.repositories.RolRepository;
import com.petzone.backend.repositories.UsuarioRolRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RegistroClienteService {

    private final UsuarioRepository usuarioRepository;

    private final ClienteRepository clienteRepository;

    private final RolRepository rolRepository;

    private final UsuarioRolRepository usuarioRolRepository;

    private final PasswordEncoder passwordEncoder;

    @Transactional
    public RespuestaRegistroDTO registrar(
            RegistroClienteDTO datos
    ) {

        // Normalizar correo

        String correo = datos.correo()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Verificar correo duplicado

        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {

            throw new CorreoRegistradoException(
                "El correo electronico ya se encuentra registrado"
            );
        }

        // Obtener el rol cliente

        Rol rolCliente = rolRepository
                .findByNombreAndEstado(
                    "cliente",
                    EstadoRegistro.activo
                )
                .orElseThrow(() ->
                    new IllegalStateException(
                        "El rol cliente no esta disponible"
                    )
                );

        // Crear usuario

        Usuario usuario = new Usuario();

        usuario.setNombre(datos.nombre().trim());

        usuario.setApellido(datos.apellido().trim());

        usuario.setCorreo(correo);

        usuario.setContrasena(
            passwordEncoder.encode(datos.contrasena())
        );

        usuario.setTelefono(datos.telefono().trim());

        usuario.setEstado(EstadoRegistro.activo);

        usuario.setCorreoVerificado(false);

        usuario.setIntentosFallidos(0);

        usuario.setVersionSesion(0);

        // Guardar usuario

        Usuario usuarioGuardado =
                usuarioRepository.saveAndFlush(usuario);

        // Crear perfil del cliente

        Cliente cliente = new Cliente();

        cliente.setUsuario(usuarioGuardado);

        cliente.setCiudad(datos.ciudad().trim());

        Cliente clienteGuardado =
                clienteRepository.saveAndFlush(cliente);

        // Asignar rol cliente

        UsuarioRol usuarioRol = new UsuarioRol(
            usuarioGuardado,
            rolCliente,
            null
        );

        usuarioRolRepository.saveAndFlush(usuarioRol);

        // Respuesta

        return new RespuestaRegistroDTO(

            "Registro realizado correctamente",

            usuarioGuardado.getIdUsuario(),

            clienteGuardado.getIdCliente()
        );
    }
}