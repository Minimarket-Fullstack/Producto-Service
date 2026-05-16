package cl.producto_service.Producto.service;

import cl.producto_service.Producto.model.Marca;
import cl.producto_service.Producto.repository.MarcaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Transactional
@Service
public class MarcaService {

    @Autowired
    private MarcaRepository marcaRepository;

    public List<Marca> obtenerTodas() {
        return marcaRepository.findAll();
    }

    public Marca buscarPorId(Long id) {
        return marcaRepository.findById(id).orElse(null);
    }

    public Marca guardar(Marca marca) {
        if (marcaRepository.existsByNombre(marca.getNombre())) {
            throw new RuntimeException("La marca ya existe.");
        }
        return marcaRepository.save(marca);
    }

    public Marca actualizar(Long id, Marca marcaNueva) {
        ///me busca la marca vieja
        Marca marcaVieja = marcaRepository.findById(id).orElse(null);

        if (marcaVieja != null) {
            ///me pasa los datos
            marcaVieja.setNombre(marcaNueva.getNombre());
            /// me guarda la marca vieja actualizada
            return marcaRepository.save(marcaVieja);
        } else {
            throw new RuntimeException("No se encontró la marca con ID: " + id);
        }
    }

    public boolean eliminar(Long id) {

        if (marcaRepository.existsById(id)) {
            marcaRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Marca> buscarPorNombre(String nombre) {
        return marcaRepository.findByNombreContainingIgnoreCase(nombre);
    }

    public List<Marca> listar() {
        return marcaRepository.findAll();
    }
}
