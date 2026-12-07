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

    // Estados a los que ventas puede pasar el pedido desde el estado actual (HU-12).
    // Un pedido enviado ya no se cancela; entregado y cancelado son finales.
    public List<EstadoPedido> getSiguientes() {
        return switch (this) {
            case PENDIENTE -> List.of(PAGADO, CANCELADO);
            case PAGADO -> List.of(EN_PREPARACION, CANCELADO);
            case EN_PREPARACION -> List.of(ENVIADO, CANCELADO);
            case ENVIADO -> List.of(ENTREGADO);
            case ENTREGADO, CANCELADO -> List.of();
        };
    }
}
