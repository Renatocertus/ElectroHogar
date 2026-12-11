package com.efe.tienda.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Factura electrónica: comprobante para empresas o personas con negocio.
 * Hereda todos los campos de Comprobante y redefine (sobrescribe) las reglas
 * propias de la factura: serie F001 y RUC de 11 dígitos.
 */
@Entity
@DiscriminatorValue("FACTURA")
public class Factura extends Comprobante {

    public Factura() {
        super();
    }

    @Override
    public String getTipoComprobante() {
        return "FACTURA";
    }

    @Override
    public String getSerieDefecto() {
        return "F001";
    }

    @Override
    public String getTipoDocumentoRequerido() {
        return "RUC";
    }

    /** La factura exige RUC: 11 dígitos que empiezan en 10 o 20. */
    @Override
    public boolean documentoValido(String numeroDocumento) {
        return numeroDocumento != null && numeroDocumento.matches("(10|20)\\d{9}");
    }
}
