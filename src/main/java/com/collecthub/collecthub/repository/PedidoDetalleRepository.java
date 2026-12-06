package com.collecthub.collecthub.repository;

import com.collecthub.collecthub.domain.PedidoDetalle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoDetalleRepository extends JpaRepository<PedidoDetalle, Integer> {

    @Query("SELECT d FROM PedidoDetalle d JOIN FETCH d.producto p "
            + "WHERE d.pedido.idPedido = :idPedido ORDER BY p.nombre ASC")
    public List<PedidoDetalle> listarPorPedido(Integer idPedido);
}
