package com.efe.tienda.service;

import com.efe.tienda.dto.StockAjusteDTO;
import com.efe.tienda.model.Categoria;
import com.efe.tienda.model.Marca;
import com.efe.tienda.model.MovimientoStock;
import com.efe.tienda.model.Producto;
import com.efe.tienda.repository.CategoriaRepository;
import com.efe.tienda.repository.MarcaRepository;
import com.efe.tienda.repository.MovimientoStockRepository;
import com.efe.tienda.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;
    private final MovimientoStockRepository movimientoStockRepository;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository,
                           MarcaRepository marcaRepository,
                           MovimientoStockRepository movimientoStockRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.marcaRepository = marcaRepository;
        this.movimientoStockRepository = movimientoStockRepository;
    }

    /** Catálogo público: solo productos activos (los "eliminados" se ocultan). */
    public List<Producto> listarTodos() {
        return productoRepository.findByActivoTrue();
    }

    public Optional<Producto> buscarPorId(Long id) {
        return productoRepository.findById(id);
    }

    public List<Producto> buscarPorCategoria(Long categoriaId) {
        return productoRepository.findByCategoriaIdAndActivoTrue(categoriaId);
    }

    public List<Producto> buscarPorTexto(String query) {
        return productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue(query);
    }

    public List<Producto> listarBajoStock() {
        return productoRepository.findProductosConBajoStock();
    }

    @Transactional
    public Producto guardarOActualizar(Producto producto) {
        return productoRepository.save(producto);
    }

    @Transactional
    public MovimientoStock registrarAjusteStock(StockAjusteDTO dto) {
        Producto producto = productoRepository.findById(dto.getProductoId())
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + dto.getProductoId()));

        int stockActual = producto.getStock();
        int nuevoStock = stockActual;

        if ("ENTRADA".equalsIgnoreCase(dto.getTipo())) {
            nuevoStock = stockActual + dto.getCantidad();
        } else if ("SALIDA".equalsIgnoreCase(dto.getTipo())) {
            if (stockActual < dto.getCantidad()) {
                throw new IllegalStateException("Stock insuficiente. Stock actual: " + stockActual + ", solicitado: " + dto.getCantidad());
            }
            nuevoStock = stockActual - dto.getCantidad();
        } else if ("AJUSTE".equalsIgnoreCase(dto.getTipo())) {
            nuevoStock = dto.getCantidad();
        }

        producto.setStock(nuevoStock);
        productoRepository.save(producto);

        MovimientoStock movimiento = new MovimientoStock();
        movimiento.setProducto(producto);
        movimiento.setTipo(dto.getTipo().toUpperCase());
        movimiento.setCantidad(dto.getCantidad());
        movimiento.setStockAnterior(stockActual);
        movimiento.setStockPosterior(nuevoStock);
        movimiento.setMotivo(dto.getMotivo() != null ? dto.getMotivo() : "Ajuste manual de inventario");
        movimiento.setUsuarioResponsable(dto.getUsuarioResponsable() != null ? dto.getUsuarioResponsable() : "Admin");
        movimiento.setFechaMovimiento(LocalDateTime.now());

        return movimientoStockRepository.save(movimiento);
    }

    public List<MovimientoStock> listarMovimientosStock(Long productoId) {
        if (productoId != null) {
            return movimientoStockRepository.findByProductoIdOrderByFechaMovimientoDesc(productoId);
        }
        return movimientoStockRepository.findTop50ByOrderByFechaMovimientoDesc();
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findByActivoTrue();
    }

    public List<Marca> listarMarcas() {
        return marcaRepository.findByActivoTrue();
    }
}
