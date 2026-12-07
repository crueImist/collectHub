package com.collecthub.collecthub.service;

import com.collecthub.collecthub.domain.ListaDeseo;
import com.collecthub.collecthub.domain.ListaDeseoId;
import com.collecthub.collecthub.domain.Producto;
import com.collecthub.collecthub.domain.Usuario;
import com.collecthub.collecthub.repository.ListaDeseoRepository;
import com.collecthub.collecthub.repository.ProductoRepository;
import com.collecthub.collecthub.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lista de deseos del cliente (HU-24). Basado en el código de Arturo, filtrando siempre por empresa.
 * Errores: IllegalArgumentException("producto") si el producto no es de la tienda del cliente o está inactivo.
 */
@Service
@RequiredArgsConstructor
public class ListaDeseoService {

    private final ListaDeseoRepository listaDeseoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<ListaDeseo> getDeseos(Integer idUsuario, Integer idEmpresa) {
        return listaDeseoRepository.listarPorUsuario(idUsuario, idEmpresa);
    }

    @Transactional(readOnly = true)
    public boolean estaEnLista(Integer idUsuario, Integer idProducto) {
        return listaDeseoRepository.existsById(new ListaDeseoId(idUsuario, idProducto));
    }

    @Transactional
    public void agregar(Integer idUsuario, Integer idEmpresa, Integer idProducto) {
        Producto producto = productoRepository.buscarPorIdYEmpresa(idProducto, idEmpresa)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new IllegalArgumentException("producto"));
        ListaDeseoId id = new ListaDeseoId(idUsuario, idProducto);
        if (listaDeseoRepository.existsById(id)) {
            return; // ya estaba guardado
        }
        Usuario usuario = usuarioRepository.buscarPorIdYEmpresa(idUsuario, idEmpresa)
                .orElseThrow(() -> new IllegalArgumentException("usuario"));
        ListaDeseo deseo = new ListaDeseo();
        deseo.setId(id);
        deseo.setUsuario(usuario);
        deseo.setProducto(producto);
        listaDeseoRepository.save(deseo);
    }

    @Transactional
    public void eliminar(Integer idUsuario, Integer idProducto) {
        ListaDeseoId id = new ListaDeseoId(idUsuario, idProducto);
        if (listaDeseoRepository.existsById(id)) {
            listaDeseoRepository.deleteById(id);
        }
    }
}
