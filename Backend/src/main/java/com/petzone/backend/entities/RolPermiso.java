package com.petzone.backend.entities;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "roles_permisos")
@Getter
@Setter
@NoArgsConstructor
public class RolPermiso {

    @EmbeddedId
    private RolPermisoId id;

    @MapsId("idRol")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @MapsId("idPermiso")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_permiso", nullable = false)
    private Permiso permiso;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asignado_por")
    private Usuario asignadoPor;

    @Column(name = "fecha_asignacion", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime fechaAsignacion;

    public RolPermiso(
            Rol rol,
            Permiso permiso,
            Usuario asignadoPor
    ) {
        this.id = new RolPermisoId(
            rol.getIdRol(),
            permiso.getIdPermiso()
        );

        this.rol = rol;
        this.permiso = permiso;
        this.asignadoPor = asignadoPor;
    }
}