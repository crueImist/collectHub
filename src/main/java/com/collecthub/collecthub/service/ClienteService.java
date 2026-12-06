package com.collecthub.collecthub.service;

import com.collecthub.collecthub.domain.EstadoPedido;
import com.collecthub.collecthub.domain.Pedido;
import com.collecthub.collecthub.domain.Rol;
import com.collecthub.collecthub.domain.Usuario;
import com.collecthub.collecthub.dto.ResumenCliente;
import com.collecthub.collecthub.repository.PedidoRepository;
import com.collecthub.collecthub.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Clientes de la empresa y su historial de compras, para el personal de ventas (HU-20).
 */
@Service
@RequiredArgsConstructor
public class ClienteService {

    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;

    @Transactional(readOnly = true)
    public List<ResumenCliente> getResumenClientes(Integer idEmpresa) {
        Map<Integer, List<Pedido>> pedidosPorCliente = pedidoRepository.listarPorEmpresa(idEmpresa)
                .stream()
                .collect(Collectors.groupingBy(p -> p.getUsuario().getIdUsuario()));

        return usuarioRepository.listarClientes(idEmpresa).stream()
                .map(cliente -> resumir(cliente,
                        pedidosPorCliente.getOrDefault(cliente.getIdUsuario(), List.of())))
                .toList();
    }

    // Solo devuelve el usuario si es cliente de esa empresa
    @Transactional(readOnly = true)
    public Optional<Usuario> getCliente(Integer idEmpresa, Integer idUsuario) {
        return usuarioRepository.buscarPorIdYEmpresa(idUsuario, idEmpresa)
                .filter(u -> u.getRoles().stream().anyMatch(r -> Rol.CLIENTE.equals(r.getNombre())));
    }

    @Transactional(readOnly = true)
    public List<Pedido> getPedidos(Integer idEmpresa, Integer idUsuario) {
        return pedidoRepository.listarPorCliente(idUsuario, idEmpresa);
    }

    // Total comprado sin contar pedidos cancelados
    public BigDecimal totalComprado(List<Pedido> pedidos) {
        return pedidos.stream()
                .filter(p -> p.getEstado() != EstadoPedido.CANCELADO)
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private ResumenCliente resumir(Usuario cliente, List<Pedido> pedidos) {
        LocalDateTime ultima = pedidos.stream()
                .map(Pedido::getFecha)
                .filter(Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);
        return new ResumenCliente(cliente, pedidos.size(), totalComprado(pedidos), ultima);
    }
}
