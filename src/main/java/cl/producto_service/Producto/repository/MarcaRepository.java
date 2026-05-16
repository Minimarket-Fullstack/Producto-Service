package cl.producto_service.Producto.repository;

import cl.producto_service.Producto.model.Marca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarcaRepository extends JpaRepository<Marca,Long> {

    boolean existsByNombre(String nombre);

    List<Marca> findByNombreContainingIgnoreCase(String nombre);

}
