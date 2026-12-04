package com.petzone.backend.security;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.petzone.backend.entities.Usuario;
import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.repositories.UsuarioRepository;
import com.petzone.backend.repositories.UsuarioRolRepository;
import com.petzone.backend.repositories.RolPermisoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PetZoneUserDetailsService
        implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    private final UsuarioRolRepository usuarioRolRepository;

    private final RolPermisoRepository rolPermisoRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        String correoNormalizado = correo
                .trim()
                .toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository
                .findByCorreoIgnoreCase(correoNormalizado)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "Credenciales incorrectas"
                    )
                );

        List<String> roles = usuarioRolRepository
                .obtenerRolesActivos(
                    usuario.getIdUsuario(),
                    EstadoRegistro.activo
                );

        List<String> permisos = rolPermisoRepository
                .obtenerPermisosActivos(
                    usuario.getIdUsuario(),
                    EstadoRegistro.activo
                );

        Set<SimpleGrantedAuthority> autoridades =
                new HashSet<>();

        for (String rol : roles) {

            autoridades.add(
                new SimpleGrantedAuthority(
                    "ROLE_" + rol.toUpperCase(Locale.ROOT)
                )
            );
        }

        for (String permiso : permisos) {

            autoridades.add(
                new SimpleGrantedAuthority(permiso)
            );
        }

        boolean habilitado =
                usuario.getEstado() == EstadoRegistro.activo
                && !roles.isEmpty();

        boolean bloqueado =
                usuario.getBloqueadoHasta() != null
                && usuario.getBloqueadoHasta()
                    .isAfter(LocalDateTime.now());

        return User.builder()
                .username(usuario.getCorreo())
                .password(usuario.getContrasena())
                .authorities(autoridades)
                .disabled(!habilitado)
                .accountLocked(bloqueado)
                .build();
    }
}