package cl.producto_service.Producto.service;

import cl.producto_service.Producto.model.Categoria;
import cl.producto_service.Producto.repository.CategoriaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Transactional
@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    public List<Categoria> obtenerTodas() {
        return categoriaRepository.findAll();
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id).orElse(null);
    }

    public Categoria guardar(Categoria categoria) {
        if (categoriaRepository.existsByNombreIgnoreCase(categoria.getNombre())) {
            throw new RuntimeException("La categoría '" + categoria.getNombre() + "' ya existe.");
        }
        return categoriaRepository.save(categoria);
    }

    public Categoria actualizar(Long id, Categoria categoriaNueva) {
        Categoria categoriaVieja = categoriaRepository.findById(id).orElse(null);

        if (categoriaVieja != null) {
            categoriaVieja.setNombre(categoriaNueva.getNombre());
            return categoriaRepository.save(categoriaVieja);
        } else {
            throw new RuntimeException("No se encontró la categoría con ID: " + id);
        }
    }

    public List<Categoria> buscarPorNombre(String nombre) {
        return categoriaRepository.findByNombreContainingIgnoreCase(nombre);
    }

    public Categoria obtenerPorId(Long id) {
        return categoriaRepository.findById(id).orElse(null);
    }

    public boolean eliminar(Long id) {

        if (categoriaRepository.existsById(id)) {
            categoriaRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }
}
