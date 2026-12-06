package com.collecthub.collecthub.domain;

import java.util.List;

/**
 * Estados de un pedido (RN-06). Coinciden con el ENUM de la tabla pedido.
 */
public enum EstadoPedido {
    PENDIENTE,
    PAGADO,
    EN_PREPARACION,
    ENVIADO,
    ENTREGADO,
    CANCELADO;

    // Pasos normales de un pedido, en orden, para mostrar su avance al cliente (HU-19)
    public List<EstadoPedido> getPasos() {
        return List.of(PENDIENTE, PAGADO, EN_PREPARACION, ENVIADO, ENTREGADO);
    }
}
