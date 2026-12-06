package com.collecthub.collecthub.service;

import com.collecthub.collecthub.domain.Carrito;
import com.collecthub.collecthub.domain.CarritoDetalle;
import com.collecthub.collecthub.domain.Producto;
import com.collecthub.collecthub.domain.Usuario;
import com.collecthub.collecthub.repository.CarritoDetalleRepository;
import com.collecthub.collecthub.repository.CarritoRepository;
import com.collecthub.collecthub.repository.ProductoRepository;
import com.collecthub.collecthub.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carrito de compras del cliente (HU-18: modificar cantidades, eliminar productos y ver el total).
 * Incluye agregar productos (HU-10) para poder llenar el carrito desde el catálogo.
 *
 * Errores: IllegalArgumentException("producto" | "linea" | "cantidad") si el dato no es válido,
 * IllegalStateException("stock") si se pide más de lo que hay en existencias.
 */
@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final CarritoDetalleRepository detalleRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<CarritoDetalle> getDetalles(Integer idUsuario, Integer idEmpresa) {
        return carritoRepository.buscarActivo(idUsuario, idEmpresa)
                .map(carrito -> detalleRepository.listarPorCarrito(carrito.getIdCarrito()))
                .orElseGet(List::of);
    }

    @Transactional
    public void agregar(Integer idUsuario, Integer idEmpresa, Integer idProducto, Integer cantidad) {
        if (cantidad == null || cantidad < 1) {
            throw new IllegalArgumentException("cantidad");
        }
        Producto producto = productoRepository.buscarPorIdYEmpresa(idProducto, idEmpresa)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new IllegalArgumentException("producto"));

        Carrito carrito = carritoRepository.buscarActivo(idUsuario, idEmpresa)
                .orElseGet(() -> crearCarrito(idUsuario, idEmpresa));

        CarritoDetalle detalle = detalleRepository
                .buscarPorProducto(carrito.getIdCarrito(), idProducto)
                .orElse(null);

        int nuevaCantidad = (detalle == null) ? cantidad : detalle.getCantidad() + cantidad;
        if (nuevaCantidad > producto.getExistencias()) {
            throw new IllegalStateException("stock");
        }
        if (detalle == null) {
            detalle = new CarritoDetalle();
            detalle.setCarrito(carrito);
            detalle.setProducto(producto);
        }
        detalle.setCantidad(nuevaCantidad);
        detalleRepository.save(detalle);
    }

    @Transactional
    public void actualizarCantidad(Integer idUsuario, Integer idEmpresa,
            Integer idCarritoDetalle, Integer cantidad) {
        CarritoDetalle detalle = detalleRepository
                .buscarDelCliente(idCarritoDetalle, idUsuario, idEmpresa)
                .orElseThrow(() -> new IllegalArgumentException("linea"));
        if (cantidad == null || cantidad < 1) {
            throw new IllegalArgumentException("cantidad");
        }
        if (cantidad > detalle.getProducto().getExistencias()) {
            throw new IllegalStateException("stock");
        }
        detalle.setCantidad(cantidad);
        detalleRepository.save(detalle);
    }

    @Transactional
    public void eliminar(Integer idUsuario, Integer idEmpresa, Integer idCarritoDetalle) {
        CarritoDetalle detalle = detalleRepository
                .buscarDelCliente(idCarritoDetalle, idUsuario, idEmpresa)
                .orElseThrow(() -> new IllegalArgumentException("linea"));
        detalleRepository.delete(detalle);
    }

    public BigDecimal calcularTotal(List<CarritoDetalle> detalles) {
        return detalles.stream()
                .map(CarritoDetalle::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int contarUnidades(List<CarritoDetalle> detalles) {
        return detalles.stream().mapToInt(CarritoDetalle::getCantidad).sum();
    }

    private Carrito crearCarrito(Integer idUsuario, Integer idEmpresa) {
        Usuario usuario = usuarioRepository.buscarPorIdYEmpresa(idUsuario, idEmpresa)
                .orElseThrow(() -> new IllegalArgumentException("usuario"));
        Carrito carrito = new Carrito();
        carrito.setUsuario(usuario);
        carrito.setEmpresa(usuario.getEmpresa());
        carrito.setActivo(true);
        return carritoRepository.save(carrito);
    }
}
