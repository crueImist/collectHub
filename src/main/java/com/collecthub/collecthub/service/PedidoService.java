package com.collecthub.collecthub.service;

import com.collecthub.collecthub.domain.Carrito;
import com.collecthub.collecthub.domain.CarritoDetalle;
import com.collecthub.collecthub.domain.DetallePedido;
import com.collecthub.collecthub.domain.Empresa;
import com.collecthub.collecthub.domain.EstadoPago;
import com.collecthub.collecthub.domain.EstadoPedido;
import com.collecthub.collecthub.domain.MovimientoInventario;
import com.collecthub.collecthub.domain.Pago;
import com.collecthub.collecthub.domain.Pedido;
import com.collecthub.collecthub.domain.Producto;
import com.collecthub.collecthub.domain.TipoMovimiento;
import com.collecthub.collecthub.dto.ResumenCompra;
import com.collecthub.collecthub.repository.CarritoDetalleRepository;
import com.collecthub.collecthub.repository.CarritoRepository;
import com.collecthub.collecthub.repository.DetallePedidoRepository;
import com.collecthub.collecthub.repository.EmpresaRepository;
import com.collecthub.collecthub.repository.MovimientoInventarioRepository;
import com.collecthub.collecthub.repository.PagoRepository;
import com.collecthub.collecthub.repository.PedidoRepository;
import com.collecthub.collecthub.repository.ProductoRepository;
import com.collecthub.collecthub.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pago del carrito (HU-11) y gestión de pedidos por ventas (HU-12).
 * Basado en el PedidoService de Arturo, adaptado a las tablas de collecthub_bd.sql.
 *
 * Errores de realizarPedido: IllegalArgumentException("direccion" | "metodo" | "vacio" | "producto"),
 * IllegalStateException("stock").
 * Errores de cambiarEstado: IllegalArgumentException("pedido"), IllegalStateException("estado").
 */
@Service
@RequiredArgsConstructor
public class PedidoService {

    private static final int MAXIMO_DIRECCION = 255;

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final CarritoRepository carritoRepository;
    private final CarritoDetalleRepository carritoDetalleRepository;
    private final ProductoRepository productoRepository;
    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final PagoRepository pagoRepository;
    private final BitacoraService bitacoraService;

    // ---- HU-11: pago del carrito ----

    @Transactional(readOnly = true)
    public Empresa getEmpresa(Integer idEmpresa) {
        return empresaRepository.findById(idEmpresa)
                .orElseThrow(() -> new IllegalArgumentException("empresa"));
    }

    // Subtotal + impuesto (porcentaje de la tienda) + costo de envío de la tienda (HU-22)
    public ResumenCompra calcularResumen(BigDecimal subtotal, Empresa empresa) {
        BigDecimal porcentaje = (empresa.getImpuestoPorcentaje() == null)
                ? BigDecimal.ZERO : empresa.getImpuestoPorcentaje();
        BigDecimal envio = (empresa.getCostoEnvio() == null) ? BigDecimal.ZERO : empresa.getCostoEnvio();
        BigDecimal impuesto = subtotal.multiply(porcentaje)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(impuesto).add(envio).setScale(2, RoundingMode.HALF_UP);
        return new ResumenCompra(subtotal.setScale(2, RoundingMode.HALF_UP), porcentaje, impuesto, envio, total);
    }

    @Transactional
    public Pedido realizarPedido(Integer idUsuario, Integer idEmpresa, String direccionEntrega, String metodoPago) {
        String direccion = (direccionEntrega == null) ? "" : direccionEntrega.trim();
        if (direccion.isEmpty() || direccion.length() > MAXIMO_DIRECCION) {
            throw new IllegalArgumentException("direccion");
        }
        Empresa empresa = getEmpresa(idEmpresa);
        if (metodoPago == null || !empresa.getMetodosPagoLista().contains(metodoPago)) {
            throw new IllegalArgumentException("metodo");
        }
        Carrito carrito = carritoRepository.buscarActivo(idUsuario, idEmpresa)
                .orElseThrow(() -> new IllegalArgumentException("vacio"));
        List<CarritoDetalle> lineas = carritoDetalleRepository.listarPorCarrito(carrito.getIdCarrito());
        if (lineas.isEmpty()) {
            throw new IllegalArgumentException("vacio");
        }

        // 1. Se bloquean los productos y se valida el stock de todos antes de guardar nada
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CarritoDetalle linea : lineas) {
            Producto producto = productoRepository
                    .buscarParaActualizar(linea.getProducto().getIdProducto(), idEmpresa)
                    .filter(Producto::isActivo)
                    .orElseThrow(() -> new IllegalArgumentException("producto"));
            if (linea.getCantidad() > producto.getExistencias()) {
                throw new IllegalStateException("stock");
            }
            linea.setProducto(producto);
            subtotal = subtotal.add(producto.getPrecio().multiply(BigDecimal.valueOf(linea.getCantidad())));
        }
        ResumenCompra resumen = calcularResumen(subtotal, empresa);

        // 2. Pedido: el pago es simulado y se aprueba de una vez (RN-08), por eso queda PAGADO
        Pedido pedido = new Pedido();
        pedido.setEmpresa(empresa);
        pedido.setUsuario(carrito.getUsuario());
        pedido.setEstado(EstadoPedido.PAGADO);
        pedido.setDireccionEntrega(direccion);
        pedido.setMetodoPago(metodoPago);
        pedido.setSubtotal(resumen.getSubtotal());
        pedido.setImpuesto(resumen.getImpuesto());
        pedido.setCostoEnvio(resumen.getCostoEnvio());
        pedido.setTotal(resumen.getTotal());
        pedido = pedidoRepository.save(pedido);

        // 3. Líneas con el precio histórico (RN-10), rebajo de existencias y movimiento de inventario
        for (CarritoDetalle linea : lineas) {
            Producto producto = linea.getProducto();
            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setPrecioHistorico(producto.getPrecio());
            detalle.setCantidad(linea.getCantidad());
            detallePedidoRepository.save(detalle);

            producto.setExistencias(producto.getExistencias() - linea.getCantidad());
            productoRepository.save(producto);
            registrarMovimiento(producto, idUsuario, pedido.getIdPedido(), TipoMovimiento.SALIDA,
                    linea.getCantidad(), "Venta - pedido #" + pedido.getIdPedido());
        }

        // 4. Pago simulado aprobado
        Pago pago = new Pago();
        pago.setEmpresa(empresa);
        pago.setPedido(pedido);
        pago.setMonto(resumen.getTotal());
        pago.setReferencia("PAGO-" + pedido.getIdPedido() + "-" + System.currentTimeMillis());
        pago.setEstado(EstadoPago.APROBADO);
        pagoRepository.save(pago);

        // 5. El carrito se cierra; la próxima compra usa uno nuevo
        carrito.setActivo(false);
        carritoRepository.save(carrito);
        return pedido;
    }

    // ---- HU-12: pedidos de la empresa para ventas ----

    @Transactional(readOnly = true)
    public List<Pedido> getPedidosEmpresa(Integer idEmpresa, EstadoPedido estado) {
        return pedidoRepository.listarPorEmpresaYEstado(idEmpresa, estado);
    }

    @Transactional(readOnly = true)
    public Optional<Pedido> getPedidoEmpresa(Integer idPedido, Integer idEmpresa) {
        return pedidoRepository.buscarPorIdYEmpresa(idPedido, idEmpresa);
    }

    @Transactional(readOnly = true)
    public List<DetallePedido> getDetalles(Integer idPedido) {
        return detallePedidoRepository.listarPorPedido(idPedido);
    }

    @Transactional
    public void cambiarEstado(Integer idPedido, Integer idEmpresa, Integer idUsuario, EstadoPedido nuevo) {
        Pedido pedido = pedidoRepository.buscarPorIdYEmpresa(idPedido, idEmpresa)
                .orElseThrow(() -> new IllegalArgumentException("pedido"));
        EstadoPedido anterior = pedido.getEstado();
        if (nuevo == null || !anterior.getSiguientes().contains(nuevo)) {
            throw new IllegalStateException("estado");
        }

        // Si se cancela un pedido que ya había rebajado existencias, se devuelven al inventario
        if (nuevo == EstadoPedido.CANCELADO
                && (anterior == EstadoPedido.PAGADO || anterior == EstadoPedido.EN_PREPARACION)) {
            for (DetallePedido detalle : detallePedidoRepository.listarPorPedido(idPedido)) {
                Producto producto = productoRepository
                        .buscarParaActualizar(detalle.getProducto().getIdProducto(), idEmpresa)
                        .orElseThrow(() -> new IllegalArgumentException("producto"));
                producto.setExistencias(producto.getExistencias() + detalle.getCantidad());
                productoRepository.save(producto);
                registrarMovimiento(producto, idUsuario, idPedido, TipoMovimiento.ENTRADA,
                        detalle.getCantidad(), "Cancelación - pedido #" + idPedido);
            }
        }
        pedido.setEstado(nuevo);
        pedidoRepository.save(pedido);
        // HU-25: el cambio de estado queda en la bitácora
        bitacoraService.registrarEstadoPedido(idEmpresa, idPedido, anterior.name(), nuevo.name());
    }

    private void registrarMovimiento(Producto producto, Integer idUsuario, Integer idPedido,
            TipoMovimiento tipo, Integer cantidad, String motivo) {
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setEmpresa(producto.getEmpresa());
        movimiento.setProducto(producto);
        movimiento.setUsuario(idUsuario == null ? null : usuarioRepository.getReferenceById(idUsuario));
        movimiento.setIdPedido(idPedido);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setMotivo(motivo);
        movimientoRepository.save(movimiento);
    }
}
