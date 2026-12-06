package com.collectHub.repository;

import com.collecthub.collecthub.domain.ListaDeseo;
import com.collecthub.collecthub.domain.ListaDeseoId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ListaDeseoRepository
        extends JpaRepository<ListaDeseo, ListaDeseoId> {

    @Query("SELECT ld FROM ListaDeseo ld "
            + "JOIN FETCH ld.producto p "
            + "WHERE ld.usuario.idUsuario = :idUsuario "
            + "AND p.activo = true "
            + "ORDER BY p.nombre ASC")
    public List<ListaDeseo> listarPorUsuario(Integer idUsuario);

    public Optional<ListaDeseo>
            findByUsuario_IdUsuarioAndProducto_IdProducto(
                    Integer idUsuario, Integer idProducto);
}
