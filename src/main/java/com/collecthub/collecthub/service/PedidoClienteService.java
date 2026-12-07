package com.collecthub.collecthub.service;

import com.collecthub.collecthub.domain.Pedido;
import com.collecthub.collecthub.domain.DetallePedido;
import com.collecthub.collecthub.repository.DetallePedidoRepository;
import com.collecthub.collecthub.repository.PedidoRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consulta del estado y el historial de pedidos de un cliente (HU-19).
 * Siempre filtra por cliente y empresa, para que nadie vea pedidos ajenos.
 */
@Service
@RequiredArgsConstructor
public class PedidoClienteService {

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detalleRepository;

    @Transactional(readOnly = true)
    public List<Pedido> getPedidos(Integer idUsuario, Integer idEmpresa) {
        return pedidoRepository.listarPorCliente(idUsuario, idEmpresa);
    }

    @Transactional(readOnly = true)
    public Optional<Pedido> getPedido(Integer idPedido, Integer idUsuario, Integer idEmpresa) {
        return pedidoRepository.buscarDelCliente(idPedido, idUsuario, idEmpresa);
    }

    @Transactional(readOnly = true)
    public List<DetallePedido> getDetalles(Integer idPedido) {
        return detalleRepository.listarPorPedido(idPedido);
    }
}
