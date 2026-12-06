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
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 
 * @author gabri
 * 
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "bitacora")
public class Bitacora implements Serializable {

    private static final long serialVersionUID = 1L;

    // Tipos de acción (mismo estilo que las constantes de Rol)
    public static final String PRECIO_CAMBIADO = "PRECIO_CAMBIADO";
    public static final String AJUSTE_INVENTARIO = "AJUSTE_INVENTARIO";
    public static final String ROL_CAMBIADO = "ROL_CAMBIADO";
    public static final String PEDIDO_ESTADO = "PEDIDO_ESTADO";

    public static final List<String> ACCIONES = List.of(
            PRECIO_CAMBIADO, AJUSTE_INVENTARIO, ROL_CAMBIADO, PEDIDO_ESTADO);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bitacora")
    private Integer idBitacora;

    @ManyToOne
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    // null fue sistema
    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(nullable = false, length = 50)
    private String accion;

    @Column(length = 500)
    private String detalle;

    // bd lo hace
    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;
}
