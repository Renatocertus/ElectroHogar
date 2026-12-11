package com.efe.tienda.repository;

import com.efe.tienda.model.RegistroPrueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistroPruebaRepository extends JpaRepository<RegistroPrueba, Long> {
    List<RegistroPrueba> findAllByOrderByIdDesc();
}
