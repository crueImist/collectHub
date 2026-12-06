package com.collecthub.collecthub.repository;

import com.collecthub.collecthub.domain.Carrito;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Integer> {

    // Carrito abierto del cliente en su empresa
    @Query("SELECT c FROM Carrito c WHERE c.usuario.idUsuario = :idUsuario "
            + "AND c.empresa.idEmpresa = :idEmpresa AND c.activo = true")
    public Optional<Carrito> buscarActivo(Integer idUsuario, Integer idEmpresa);
}
