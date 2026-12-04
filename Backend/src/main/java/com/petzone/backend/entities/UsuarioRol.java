package com.petzone.backend.entities;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuarios_roles")
@Getter
@Setter
@NoArgsConstructor
public class UsuarioRol {

    @EmbeddedId
    private UsuarioRolId id;

    @MapsId("idUsuario")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @MapsId("idRol")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asignado_por")
    private Usuario asignadoPor;

    @Column(name = "fecha_asignacion", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime fechaAsignacion;

    public UsuarioRol(
            Usuario usuario,
            Rol rol,
            Usuario asignadoPor
    ) {
        this.id = new UsuarioRolId(
            usuario.getIdUsuario(),
            rol.getIdRol()
        );

        this.usuario = usuario;
        this.rol = rol;
        this.asignadoPor = asignadoPor;
    }
}