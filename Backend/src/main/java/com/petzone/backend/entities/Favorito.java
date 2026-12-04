package com.petzone.backend.entities;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "favoritos")
@Getter
@Setter
@NoArgsConstructor
public class Favorito {

    @EmbeddedId
    private FavoritoId id;

    @MapsId("idCliente")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;

    @MapsId("idProducto")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto")
    private Producto producto;

    public Favorito(
            Cliente cliente,
            Producto producto
    ) {

        this.cliente = cliente;

        this.producto = producto;

        this.id = new FavoritoId(

            cliente.getIdCliente(),

            producto.getIdProducto()

        );

    }

}