package com.collecthub.collecthub.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Producto guardado por un cliente en su lista de deseos (HU-24). Basado en el código de Arturo.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "lista_deseo")
public class ListaDeseo implements Serializable {

    private static final long serialVersionUID = 1L;

    @EmbeddedId
    private ListaDeseoId id;

    @ManyToOne
    @MapsId("idUsuario")
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @ManyToOne
    @MapsId("idProducto")
    @JoinColumn(name = "id_producto")
    private Producto producto;

    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;
}
