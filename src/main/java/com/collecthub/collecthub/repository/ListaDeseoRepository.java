package com.collecthub.collecthub.repository;

import com.collecthub.collecthub.domain.ListaDeseo;
import com.collecthub.collecthub.domain.ListaDeseoId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ListaDeseoRepository extends JpaRepository<ListaDeseo, ListaDeseoId> {

    // Lista del cliente en su tienda, solo con productos activos (HU-24)
    @Query("SELECT ld FROM ListaDeseo ld JOIN FETCH ld.producto p "
            + "WHERE ld.usuario.idUsuario = :idUsuario AND p.empresa.idEmpresa = :idEmpresa "
            + "AND p.activo = true ORDER BY p.nombre ASC")
    public List<ListaDeseo> listarPorUsuario(Integer idUsuario, Integer idEmpresa);
}
