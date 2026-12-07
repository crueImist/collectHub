package com.collecthub.collecthub.repository;

import com.collecthub.collecthub.domain.ProductoImagen;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoImagenRepository extends JpaRepository<ProductoImagen, Integer> {

    // Galería del producto en el orden en que se subieron (HU-16 y HU-17)
    @Query("SELECT i FROM ProductoImagen i WHERE i.producto.idProducto = :idProducto ORDER BY i.orden ASC")
    public List<ProductoImagen> listarPorProducto(Integer idProducto);

    @Query("SELECT COALESCE(MAX(i.orden), 0) FROM ProductoImagen i WHERE i.producto.idProducto = :idProducto")
    public Integer ultimoOrden(Integer idProducto);
}
