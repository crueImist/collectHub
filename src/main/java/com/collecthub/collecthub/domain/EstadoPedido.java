package com.collecthub.collecthub.domain;

/** Mismos valores que el ENUM estado de la tabla pedido en collecthub_bd.sql */
public enum EstadoPedido {
    PENDIENTE,
    PAGADO,
    EN_PREPARACION,
    ENVIADO,
    ENTREGADO,
    CANCELADO
}
