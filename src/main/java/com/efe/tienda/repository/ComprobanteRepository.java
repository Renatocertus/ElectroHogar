package com.efe.tienda.repository;

import com.efe.tienda.model.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {
    Optional<Comprobante> findByPedidoId(Long pedidoId);
    Optional<Comprobante> findBySerieAndNumero(String serie, String numero);

    // Cada tipo de comprobante tiene su propia serie (B001 boletas, F001 facturas),
    // por eso el correlativo se calcula contando por serie.
    long countBySerie(String serie);
}
