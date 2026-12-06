package com.collectHub.service;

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

@Service
@RequiredArgsConstructor
public class ListaDeseoService {

    private final ListaDeseoRepository listaDeseoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<ListaDeseo> listar(Integer idUsuario) {
        return listaDeseoRepository.listarPorUsuario(idUsuario);
    }

    @Transactional
    public void agregar(Integer idUsuario, Integer idProducto) {

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("usuario"));

        Producto producto = productoRepository.findById(idProducto)
                .filter(Producto::isActivo)
                .orElseThrow(() -> new IllegalArgumentException("producto"));

        if (usuario.getEmpresa() == null
                || !usuario.getEmpresa().getIdEmpresa().equals(
                        producto.getEmpresa().getIdEmpresa())) {
            throw new IllegalArgumentException("empresa");
        }

        boolean existe = listaDeseoRepository
                .findByUsuario_IdUsuarioAndProducto_IdProducto(
                        idUsuario, idProducto)
                .isPresent();

        if (!existe) {
            ListaDeseo deseo = new ListaDeseo();

            ListaDeseoId id = new ListaDeseoId();
            id.setIdUsuario(idUsuario);
            id.setIdProducto(idProducto);

            deseo.setId(id);
            deseo.setUsuario(usuario);
            deseo.setProducto(producto);

            listaDeseoRepository.save(deseo);
        }
    }

    @Transactional
    public void eliminar(Integer idUsuario, Integer idProducto) {

        ListaDeseoId id =
                new ListaDeseoId(idUsuario, idProducto);

        listaDeseoRepository.deleteById(id);
    }
}
