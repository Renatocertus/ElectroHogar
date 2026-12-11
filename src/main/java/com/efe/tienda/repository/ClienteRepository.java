package com.efe.tienda.repository;

import com.efe.tienda.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByNumeroDocumento(String numeroDocumento);
    Optional<Cliente> findByCorreo(String correo);
    Optional<Cliente> findByUsuarioId(Long usuarioId);
    List<Cliente> findAllByOrderByIdDesc();
    boolean existsByNumeroDocumento(String numeroDocumento);
}
