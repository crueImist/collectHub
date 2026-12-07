package com.collecthub.collecthub.repository;

import com.collecthub.collecthub.domain.DetallePedido;
import com.collecthub.collecthub.domain.EstadoPedido;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Integer> {

    // ---- Ya existía en el código pendiente de HU-10 a 12 (carrito y pedidos) ----
    List<DetallePedido> findByPedidoIdPedido(Integer idPedido);

    // RN-11: un producto con pedidos no se elimina, se inactiva (HU-16)
    boolean existsByProductoIdProducto(Integer idProducto);

    // ---- HU-19 y HU-20: líneas de un pedido con su producto, ordenadas por nombre ----
    @Query("SELECT d FROM DetallePedido d JOIN FETCH d.producto p "
            + "WHERE d.pedido.idPedido = :idPedido ORDER BY p.nombre ASC")
    public List<DetallePedido> listarPorPedido(Integer idPedido);

    // ---- HU-21: reportes de ventas (JPQL) ----
    // idCategoria = 0 e idProducto = 0 significan "todos" (igual que en ProductoRepository.buscar).
    // Solo cuentan los pedidos cuyo estado viene en "estados".

    // Columnas: [0] id producto, [1] código, [2] nombre, [3] categoría, [4] unidades, [5] monto
    @Query("SELECT d.producto.idProducto, d.producto.codigo, d.producto.nombre, "
            + "d.producto.categoria.descripcion, SUM(d.cantidad), SUM(d.cantidad * d.precioHistorico) "
            + "FROM DetallePedido d "
            + "WHERE d.pedido.empresa.idEmpresa = :idEmpresa AND d.pedido.estado IN :estados "
            + "AND d.pedido.fecha >= :desde AND d.pedido.fecha < :hasta "
            + "AND (:idCategoria = 0 OR d.producto.categoria.idCategoria = :idCategoria) "
            + "AND (:idProducto = 0 OR d.producto.idProducto = :idProducto) "
            + "GROUP BY d.producto.idProducto, d.producto.codigo, d.producto.nombre, d.producto.categoria.descripcion "
            + "ORDER BY SUM(d.cantidad * d.precioHistorico) DESC")
    public List<Object[]> ventasPorProducto(Integer idEmpresa, List<EstadoPedido> estados,
            LocalDateTime desde, LocalDateTime hasta, Integer idCategoria, Integer idProducto);

    // Columnas: [0] id categoría, [1] categoría, [2] unidades, [3] monto
    @Query("SELECT d.producto.categoria.idCategoria, d.producto.categoria.descripcion, "
            + "SUM(d.cantidad), SUM(d.cantidad * d.precioHistorico) "
            + "FROM DetallePedido d "
            + "WHERE d.pedido.empresa.idEmpresa = :idEmpresa AND d.pedido.estado IN :estados "
            + "AND d.pedido.fecha >= :desde AND d.pedido.fecha < :hasta "
            + "AND (:idCategoria = 0 OR d.producto.categoria.idCategoria = :idCategoria) "
            + "AND (:idProducto = 0 OR d.producto.idProducto = :idProducto) "
            + "GROUP BY d.producto.categoria.idCategoria, d.producto.categoria.descripcion "
            + "ORDER BY SUM(d.cantidad * d.precioHistorico) DESC")
    public List<Object[]> ventasPorCategoria(Integer idEmpresa, List<EstadoPedido> estados,
            LocalDateTime desde, LocalDateTime hasta, Integer idCategoria, Integer idProducto);

    // Cantidad de pedidos distintos que entran en el reporte
    @Query("SELECT COUNT(DISTINCT d.pedido.idPedido) FROM DetallePedido d "
            + "WHERE d.pedido.empresa.idEmpresa = :idEmpresa AND d.pedido.estado IN :estados "
            + "AND d.pedido.fecha >= :desde AND d.pedido.fecha < :hasta "
            + "AND (:idCategoria = 0 OR d.producto.categoria.idCategoria = :idCategoria) "
            + "AND (:idProducto = 0 OR d.producto.idProducto = :idProducto)")
    public Long contarPedidos(Integer idEmpresa, List<EstadoPedido> estados,
            LocalDateTime desde, LocalDateTime hasta, Integer idCategoria, Integer idProducto);
}
