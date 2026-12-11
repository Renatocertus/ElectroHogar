package com.efe.tienda.service;

import com.efe.tienda.dto.ClienteForm;
import com.efe.tienda.model.Cliente;
import com.efe.tienda.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> listarRecientes() {
        return clienteRepository.findAllByOrderByIdDesc();
    }

    public boolean existeDocumento(String numeroDocumento) {
        return clienteRepository.existsByNumeroDocumento(numeroDocumento.trim());
    }

    /** Convierte el formulario en entidad y lo guarda en la base de datos. */
    @Transactional
    public Cliente registrar(ClienteForm form) {
        Cliente cliente = new Cliente();
        cliente.setTipoDocumento(form.getTipoDocumento());
        cliente.setNumeroDocumento(form.getNumeroDocumento().trim());
        cliente.setNombres(form.getNombres().trim());
        cliente.setApellidos(form.getApellidos().trim());
        cliente.setSexo(form.getSexo());
        cliente.setCorreo(form.getCorreo().trim().toLowerCase());
        cliente.setTelefono(form.getTelefono());
        return clienteRepository.save(cliente);
    }
}
