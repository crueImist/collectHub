package com.collecthub.collecthub.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.*;

/**
 * Línea de un pedido. Guarda el precio que tenía el producto al comprar (RN-10).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pedido_detalle",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_pedido", "id_producto"}))
public class PedidoDetalle implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido_detalle")
    private Integer idPedidoDetalle;

    @ManyToOne
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;

    @ManyToOne
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "precio_historico", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioHistorico;

    @Column(nullable = false)
    private Integer cantidad;

    @Transient
    public BigDecimal getSubtotal() {
        return precioHistorico.multiply(BigDecimal.valueOf(cantidad));
    }
}
