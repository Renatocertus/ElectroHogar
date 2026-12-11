package com.efe.tienda.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Boleta de venta electrónica: comprobante para personas naturales.
 * Hereda todos los campos de Comprobante (serie, número, cliente, montos)
 * y solo define lo que la diferencia de una factura.
 */
@Entity
@DiscriminatorValue("BOLETA")
public class Boleta extends Comprobante {

    public Boleta() {
        super();
    }

    @Override
    public String getTipoComprobante() {
        return "BOLETA";
    }

    @Override
    public String getSerieDefecto() {
        return "B001";
    }

    @Override
    public String getTipoDocumentoRequerido() {
        return "DNI";
    }

    /** La boleta se emite con DNI: 8 dígitos numéricos. */
    @Override
    public boolean documentoValido(String numeroDocumento) {
        return numeroDocumento != null && numeroDocumento.matches("\\d{8}");
    }
}
