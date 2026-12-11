package com.efe.tienda.service;

import com.efe.tienda.dto.ItemVentaDTO;
import com.efe.tienda.dto.VentaRequestDTO;
import com.efe.tienda.model.*;
import com.efe.tienda.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class VentaService {

    private final PedidoRepository pedidoRepository;
    private final PedidoDetalleRepository pedidoDetalleRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final ComprobanteRepository comprobanteRepository;
    private final MovimientoStockRepository movimientoStockRepository;

    public VentaService(PedidoRepository pedidoRepository,
                        PedidoDetalleRepository pedidoDetalleRepository,
                        ProductoRepository productoRepository,
                        ClienteRepository clienteRepository,
                        ComprobanteRepository comprobanteRepository,
                        MovimientoStockRepository movimientoStockRepository) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoDetalleRepository = pedidoDetalleRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
        this.comprobanteRepository = comprobanteRepository;
        this.movimientoStockRepository = movimientoStockRepository;
    }

    @Transactional
    public Pedido procesarVenta(VentaRequestDTO dto) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe contener al menos un producto.");
        }
        if (dto.getNumeroDocumento() == null || dto.getNumeroDocumento().isBlank()) {
            throw new IllegalArgumentException("Debe indicar el número de documento del cliente.");
        }

        // 1. Registrar o recuperar el Cliente
        Cliente cliente = clienteRepository.findByNumeroDocumento(dto.getNumeroDocumento())
                .orElseGet(() -> {
                    Cliente nuevo = new Cliente();
                    nuevo.setTipoDocumento(dto.getTipoDocumento() != null ? dto.getTipoDocumento() : "DNI");
                    nuevo.setNumeroDocumento(dto.getNumeroDocumento());
                    nuevo.setNombres(dto.getNombres());
                    nuevo.setApellidos(dto.getApellidos());
                    nuevo.setCorreo(dto.getCorreo());
                    nuevo.setTelefono(dto.getTelefono());
                    nuevo.setDireccion(dto.getDireccion());
                    return clienteRepository.save(nuevo);
                });

        // 2. Generar Código único de Pedido
        String codigoPedido = "PED-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS"))
                + "-" + (int) (Math.random() * 90 + 10);

        Pedido pedido = new Pedido();
        pedido.setCodigo(codigoPedido);
        pedido.setCliente(cliente);
        pedido.setMetodoEntrega(dto.getMetodoEntrega() != null ? dto.getMetodoEntrega() : "Delivery");
        pedido.setDireccionEnvio(dto.getDireccionEnvio() != null ? dto.getDireccionEnvio() : dto.getDireccion());
        // El costo de envío nunca puede ser negativo
        BigDecimal envio = dto.getCostoEnvio() != null ? dto.getCostoEnvio() : BigDecimal.ZERO;
        pedido.setCostoEnvio(envio.max(BigDecimal.ZERO));
        pedido.setFechaEmision(LocalDateTime.now());
        pedido.setEstado("PAGO APROBADO");

        BigDecimal subtotalAcumulado = BigDecimal.ZERO;

        // 3. Procesar Items y Descontar Stock
        for (ItemVentaDTO itemDTO : dto.getItems()) {
            Producto producto = productoRepository.findById(itemDTO.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto ID " + itemDTO.getProductoId() + " no encontrado."));

            if (itemDTO.getCantidad() == null || itemDTO.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad de cada producto debe ser mayor a cero.");
            }
            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalStateException("El producto " + producto.getNombre() + " ya no está disponible.");
            }
            if (producto.getStock() < itemDTO.getCantidad()) {
                throw new IllegalStateException("Stock insuficiente para: " + producto.getNombre() + ". Disponible: " + producto.getStock());
            }

            int stockAnterior = producto.getStock();
            int nuevoStock = stockAnterior - itemDTO.getCantidad();
            producto.setStock(nuevoStock);
            productoRepository.save(producto);

            // Registrar movimiento de salida en kardex
            MovimientoStock kardex = new MovimientoStock();
            kardex.setProducto(producto);
            kardex.setTipo("SALIDA");
            kardex.setCantidad(itemDTO.getCantidad());
            kardex.setStockAnterior(stockAnterior);
            kardex.setStockPosterior(nuevoStock);
            kardex.setMotivo("Venta realizada en " + codigoPedido);
            kardex.setUsuarioResponsable("Sistema / Venta Web");
            kardex.setFechaMovimiento(LocalDateTime.now());
            movimientoStockRepository.save(kardex);

            // Calcular precio considerando si tiene oferta activa
            BigDecimal precioEfectivo = (producto.getOferta() != null && producto.getOferta().compareTo(BigDecimal.ZERO) > 0)
                    ? producto.getOferta()
                    : producto.getPrecio();

            BigDecimal subtotalLinea = precioEfectivo.multiply(BigDecimal.valueOf(itemDTO.getCantidad()));
            subtotalAcumulado = subtotalAcumulado.add(subtotalLinea);

            PedidoDetalle detalle = new PedidoDetalle();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setCantidad(itemDTO.getCantidad());
            detalle.setPrecioUnitario(precioEfectivo);
            detalle.setSubtotal(subtotalLinea);
            pedido.getDetalles().add(detalle);
        }

        // 4. Cálculos tributarios (IGV 18% Perú)
        // Los precios y el envío ya incluyen IGV: se desglosa sobre el total, así base + IGV = total
        BigDecimal totalConEnvio = subtotalAcumulado.add(pedido.getCostoEnvio());
        BigDecimal baseImponible = totalConEnvio.divide(BigDecimal.valueOf(1.18), 2, RoundingMode.HALF_UP);
        BigDecimal igv = totalConEnvio.subtract(baseImponible);

        pedido.setSubtotal(baseImponible);
        pedido.setIgv(igv);
        pedido.setTotal(totalConEnvio);

        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        // 5. Facturación Electrónica (HERENCIA + POLIMORFISMO)
        //    Se crea una Boleta o una Factura; ambas son un Comprobante.
        //    Cada subclase aporta su serie y su regla de validación del documento.
        Comprobante comprobante = crearComprobante(dto.getTipoComprobante());
        if (!comprobante.documentoValido(dto.getNumeroDocumento())) {
            throw new IllegalArgumentException("Para emitir una " + comprobante.getTipoComprobante().toLowerCase()
                    + " se requiere un " + comprobante.getTipoDocumentoRequerido() + " válido.");
        }
        long correlativo = comprobanteRepository.countBySerie(comprobante.getSerieDefecto()) + 1;
        comprobante.asignarNumeracion(correlativo);
        comprobante.setPedido(pedidoGuardado);
        comprobante.setClienteDocumento(dto.getNumeroDocumento());
        comprobante.setClienteRazonSocial(
                comprobante instanceof Factura && dto.getRazonSocial() != null && !dto.getRazonSocial().isBlank()
                        ? dto.getRazonSocial()
                        : dto.getNombres() + " " + dto.getApellidos()
        );
        comprobante.setClienteDireccion(dto.getDireccion());
        comprobante.setSubtotal(baseImponible);
        comprobante.setIgv(igv);
        comprobante.setTotal(totalConEnvio);
        comprobante.setFechaEmision(LocalDateTime.now());
        comprobante.setEstadoSunat("ACEPTADO");

        comprobanteRepository.save(comprobante);
        pedidoGuardado.setComprobante(comprobante);

        return pedidoGuardado;
    }

    /** Fábrica: devuelve la subclase de Comprobante que corresponde al tipo pedido. */
    private Comprobante crearComprobante(String tipo) {
        if ("FACTURA".equalsIgnoreCase(tipo)) {
            return new Factura();
        }
        return new Boleta();
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAllByOrderByFechaEmisionDesc();
    }

    public List<Pedido> listarPorCliente(Long clienteId) {
        return pedidoRepository.findByClienteIdOrderByFechaEmisionDesc(clienteId);
    }

    public Optional<Pedido> buscarPorId(Long id) {
        return pedidoRepository.findById(id);
    }

    @Transactional
    public Pedido cambiarEstado(Long id, String nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado: " + id));
        pedido.setEstado(nuevoEstado.toUpperCase());
        return pedidoRepository.save(pedido);
    }

    public List<Comprobante> listarComprobantes() {
        return comprobanteRepository.findAll();
    }
}
