package com.efe.tienda.service;

import com.efe.tienda.dto.CategoriaForm;
import com.efe.tienda.model.Categoria;
import com.efe.tienda.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAllByOrderByIdAsc();
    }

    public boolean existeCodigo(String codigo) {
        return categoriaRepository.existsByCodigoIgnoreCase(codigo.trim());
    }

    public boolean existeNombre(String nombre) {
        return categoriaRepository.existsByNombreIgnoreCase(nombre.trim());
    }

    /** Convierte el formulario en entidad y lo guarda en la base de datos. */
    @Transactional
    public Categoria registrar(CategoriaForm form) {
        Categoria categoria = new Categoria(
                form.getCodigo().trim().toUpperCase(),
                form.getNombre().trim(),
                form.getDescripcion().trim(),
                "🏷️"
        );
        return categoriaRepository.save(categoria);
    }
}
