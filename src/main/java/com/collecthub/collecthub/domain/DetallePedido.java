package com.collecthub.collecthub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Tabla pedido_detalle de collecthub_bd.sql (equivale a la tabla venta de Tienda). */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "pedido_detalle")
public class DetallePedido implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido_detalle")
    private Integer idPedidoDetalle;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    // Precio que tenía el producto al momento de la compra (RN-10)
    @Column(name = "precio_historico", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioHistorico;

    @Column(nullable = false)
    private Integer cantidad;

    // Subtotal de la línea con el precio histórico (HU-19 y HU-20)
    public BigDecimal getSubtotal() {
        return precioHistorico.multiply(BigDecimal.valueOf(cantidad));
    }
}
