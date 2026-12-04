package com.petzone.backend.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class EstadoPagoConverter
        implements AttributeConverter<EstadoPago, String> {

    @Override
    public String convertToDatabaseColumn(EstadoPago estado) {

        if (estado == null) {
            return null;
        }

        if (estado == EstadoPago.Reembolso_pendiente) {
            return "Reembolso pendiente";
        }

        return estado.name();

    }

    @Override
    public EstadoPago convertToEntityAttribute(String estado) {

        if (estado == null) {
            return null;
        }

        if (estado.equals("Reembolso pendiente")) {
            return EstadoPago.Reembolso_pendiente;
        }

        return EstadoPago.valueOf(estado);

    }

}