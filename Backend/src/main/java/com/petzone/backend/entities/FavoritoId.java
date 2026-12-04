package com.petzone.backend.entities;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class FavoritoId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "id_producto")
    private Integer idProducto;

}