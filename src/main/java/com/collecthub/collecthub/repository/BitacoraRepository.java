package com.collecthub.collecthub.repository;

import com.collecthub.collecthub.domain.Bitacora;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * 
 * @author gabri
 * 
 */

@Repository
public interface BitacoraRepository extends JpaRepository<Bitacora, Integer> {

    // accion = '' significa "todas"; el servicio manda fechas por defecto si no hay filtro
    @Query("SELECT b FROM Bitacora b LEFT JOIN FETCH b.usuario "
            + "WHERE b.empresa.idEmpresa = :idEmpresa "
            + "AND (:accion = '' OR b.accion = :accion) "
            + "AND b.fechaCreacion >= :desde AND b.fechaCreacion < :hasta "
            + "ORDER BY b.idBitacora DESC")
    public List<Bitacora> buscar(Integer idEmpresa, String accion,
            LocalDateTime desde, LocalDateTime hasta, Pageable pageable);
}
