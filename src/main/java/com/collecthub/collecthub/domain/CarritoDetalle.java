package com.collecthub.collecthub.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.*;

/**
 * Línea del carrito: un producto y la cantidad que el cliente quiere comprar (HU-18).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "carrito_detalle",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_carrito", "id_producto"}))
public class CarritoDetalle implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_carrito_detalle")
    private Integer idCarritoDetalle;

    @ManyToOne
    @JoinColumn(name = "id_carrito", nullable = false)
    private Carrito carrito;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    // Subtotal con el precio actual del producto (en el carrito todavía no hay precio histórico)
    @Transient
    public BigDecimal getSubtotal() {
        return producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }
}
