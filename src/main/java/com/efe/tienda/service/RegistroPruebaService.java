package com.efe.tienda.service;

import com.efe.tienda.dto.RegistroPruebaForm;
import com.efe.tienda.model.RegistroPrueba;
import com.efe.tienda.repository.RegistroPruebaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RegistroPruebaService {

    private final RegistroPruebaRepository registroPruebaRepository;

    public RegistroPruebaService(RegistroPruebaRepository registroPruebaRepository) {
        this.registroPruebaRepository = registroPruebaRepository;
    }

    public List<RegistroPrueba> listar() {
        return registroPruebaRepository.findAllByOrderByIdDesc();
    }

    @Transactional
    public RegistroPrueba registrar(RegistroPruebaForm form) {
        RegistroPrueba r = new RegistroPrueba();
        r.setNombreCliente(form.getNombreCliente().trim());
        r.setTelefonoCliente(form.getTelefonoCliente() == null ? null : form.getTelefonoCliente().trim());
        r.setNombreMascota(form.getNombreMascota().trim());
        r.setEspecie(form.getEspecie().trim());
        r.setRaza(form.getRaza().trim());
        r.setEdad(form.getEdad() == null ? null : form.getEdad().trim());
        r.setMotivoConsulta(form.getMotivoConsulta().trim());
        return registroPruebaRepository.save(r);
    }
}
