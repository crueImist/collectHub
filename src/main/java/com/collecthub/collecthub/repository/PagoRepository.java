package com.collecthub.collecthub.repository;

import com.collecthub.collecthub.domain.Pago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {

    List<Pago> findByPedidoIdPedido(Integer idPedido);
}
