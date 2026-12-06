package com.collecthub.collecthub.repository;

import com.collecthub.collecthub.domain.Pedido;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    // Historial de un cliente en una empresa, del más reciente al más antiguo (HU-19 y HU-20)
    @Query("SELECT p FROM Pedido p WHERE p.usuario.idUsuario = :idUsuario "
            + "AND p.empresa.idEmpresa = :idEmpresa ORDER BY p.fecha DESC, p.idPedido DESC")
    public List<Pedido> listarPorCliente(Integer idUsuario, Integer idEmpresa);

    // Un pedido solo si es de ese cliente y de esa empresa
    @Query("SELECT p FROM Pedido p WHERE p.idPedido = :idPedido "
            + "AND p.usuario.idUsuario = :idUsuario AND p.empresa.idEmpresa = :idEmpresa")
    public Optional<Pedido> buscarDelCliente(Integer idPedido, Integer idUsuario, Integer idEmpresa);

    // Todos los pedidos de la empresa, para armar el resumen de cada cliente (HU-20)
    @Query("SELECT p FROM Pedido p WHERE p.empresa.idEmpresa = :idEmpresa")
    public List<Pedido> listarPorEmpresa(Integer idEmpresa);
}
