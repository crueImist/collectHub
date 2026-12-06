package com.collecthub.collecthub.repository;

import com.collecthub.collecthub.domain.RecuperacionClave;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * 
 * @author gabri
 * 
 */

@Repository
public interface RecuperacionClaveRepository extends JpaRepository<RecuperacionClave, Integer> {

    Optional<RecuperacionClave> findByToken(String token);

    @Modifying(flushAutomatically = true)
    @Query("UPDATE RecuperacionClave r SET r.usado = true WHERE r.usuario.idUsuario = :idUsuario AND r.usado = false")
    int invalidarPendientes(Integer idUsuario);
}
