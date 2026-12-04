package com.petzone.backend.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class EstadoPedidoConverter
        implements AttributeConverter<EstadoPedido, String> {

    @Override
    public String convertToDatabaseColumn(
            EstadoPedido estado
    ) {

        if (estado == null) {
            return null;
        }

        if (estado == EstadoPedido.En_preparacion) {
            return "En preparación";
        }

        return estado.name();

    }

    @Override
    public EstadoPedido convertToEntityAttribute(
            String estado
    ) {

        if (estado == null) {
            return null;
        }

        if (estado.equals("En preparación")) {
            return EstadoPedido.En_preparacion;
        }

        return EstadoPedido.valueOf(estado);

    }

}