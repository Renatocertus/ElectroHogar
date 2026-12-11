package com.efe.tienda.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Clase base (abstracta) de los comprobantes de pago electrónicos.
 *
 * HERENCIA: Boleta y Factura extienden esta clase. Se usa la estrategia
 * SINGLE_TABLE: las dos subclases se guardan en la misma tabla "comprobantes"
 * y la columna "tipo_comprobante" (discriminador) indica si la fila es una
 * BOLETA o una FACTURA.
 *
 * POLIMORFISMO: cada subclase define su propia serie, el tipo de documento que
 * acepta y cómo valida el documento del cliente.
 */
@Entity
@Table(name = "comprobantes")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_comprobante", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Comprobante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    @JsonIgnore
    private Pedido pedido;

    @Column(nullable = false, length = 10)
    private String serie; // B001, F001

    @Column(nullable = false, length = 20)
    private String numero; // 00000001

    @Column(name = "cliente_documento", nullable = false, length = 20)
    private String clienteDocumento;

    @Column(name = "cliente_razon_social", nullable = false, length = 150)
    private String clienteRazonSocial;

    @Column(name = "cliente_direccion", length = 200)
    private String clienteDireccion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal igv;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "fecha_emision")
    private LocalDateTime fechaEmision = LocalDateTime.now();

    @Column(name = "estado_sunat", length = 20)
    private String estadoSunat = "ACEPTADO";

    protected Comprobante() {}

    // ===== Métodos que cada subclase debe implementar (polimorfismo) =====

    /** Tipo de comprobante: "BOLETA" o "FACTURA" (es el valor del discriminador). */
    public abstract String getTipoComprobante();

    /** Serie que SUNAT asigna a este tipo de comprobante (B001 o F001). */
    public abstract String getSerieDefecto();

    /** Tipo de documento del cliente que exige el comprobante (DNI o RUC). */
    public abstract String getTipoDocumentoRequerido();

    /** Valida el número de documento del cliente según el tipo de comprobante. */
    public abstract boolean documentoValido(String numeroDocumento);

    // ===== Comportamiento común heredado por Boleta y Factura =====

    /** Número completo del comprobante, por ejemplo "B001-00000012". */
    public String getNumeroCompleto() {
        return serie + "-" + numero;
    }

    /** Asigna la serie por defecto y el correlativo con 8 dígitos. */
    public void asignarNumeracion(long correlativo) {
        this.serie = getSerieDefecto();
        this.numero = String.format("%08d", correlativo);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }

    public String getSerie() { return serie; }
    public void setSerie(String serie) { this.serie = serie; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getClienteDocumento() { return clienteDocumento; }
    public void setClienteDocumento(String clienteDocumento) { this.clienteDocumento = clienteDocumento; }

    public String getClienteRazonSocial() { return clienteRazonSocial; }
    public void setClienteRazonSocial(String clienteRazonSocial) { this.clienteRazonSocial = clienteRazonSocial; }

    public String getClienteDireccion() { return clienteDireccion; }
    public void setClienteDireccion(String clienteDireccion) { this.clienteDireccion = clienteDireccion; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal igv) { this.igv = igv; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDateTime fechaEmision) { this.fechaEmision = fechaEmision; }

    public String getEstadoSunat() { return estadoSunat; }
    public void setEstadoSunat(String estadoSunat) { this.estadoSunat = estadoSunat; }
}
