package com.collecthub.collecthub.repository;

import com.collecthub.collecthub.domain.CarritoDetalle;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CarritoDetalleRepository extends JpaRepository<CarritoDetalle, Integer> {

    @Query("SELECT d FROM CarritoDetalle d JOIN FETCH d.producto p "
            + "WHERE d.carrito.idCarrito = :idCarrito ORDER BY p.nombre ASC")
    public List<CarritoDetalle> listarPorCarrito(Integer idCarrito);

    @Query("SELECT d FROM CarritoDetalle d WHERE d.carrito.idCarrito = :idCarrito "
            + "AND d.producto.idProducto = :idProducto")
    public Optional<CarritoDetalle> buscarPorProducto(Integer idCarrito, Integer idProducto);

    // Solo devuelve la línea si pertenece al carrito abierto de ese cliente y empresa
    @Query("SELECT d FROM CarritoDetalle d WHERE d.idCarritoDetalle = :idCarritoDetalle "
            + "AND d.carrito.usuario.idUsuario = :idUsuario "
            + "AND d.carrito.empresa.idEmpresa = :idEmpresa AND d.carrito.activo = true")
    public Optional<CarritoDetalle> buscarDelCliente(Integer idCarritoDetalle, Integer idUsuario,
            Integer idEmpresa);
}
