package cl.producto_service.Producto.repository;

import cl.producto_service.Producto.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@Repository
public interface ProductoRepository extends JpaRepository<Producto,Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    List<Producto> findByNombre(String nombre);

    List<Producto> findByFechaVencimientoBefore(LocalDate fecha);

    List<Producto> findByFechaIngreso(LocalDate fecha);

    List<Producto> findByCategoriaId(Long categoriaId);






}
