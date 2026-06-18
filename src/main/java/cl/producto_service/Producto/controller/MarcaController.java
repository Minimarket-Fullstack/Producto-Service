package cl.producto_service.Producto.controller;

import cl.producto_service.Producto.model.Marca;
import cl.producto_service.Producto.repository.MarcaRepository;
import cl.producto_service.Producto.service.MarcaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping({"/api/v1/marcas", "/api/marcas"})
public class MarcaController {
    @Autowired
    private MarcaService marcaService;

    @GetMapping
    public ResponseEntity<?> listarMarcas() {
        try {
            List<Marca> marcas = marcaService.listar();
            return ResponseEntity.ok(marcas);
        } catch (Exception e) {
            Map<String, String> respuesta = new HashMap<>();
            respuesta.put("error", "Error al obtener la lista de marcas");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
    }

    @PostMapping
    public ResponseEntity<?> guardarMarca(@Valid @RequestBody Marca marca, BindingResult result) {
        try {
            if (result.hasErrors()) {
                Map<String, String> errores = new HashMap<>();
                result.getFieldErrors().forEach(err -> errores.put(err.getField(), err.getDefaultMessage()));
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
            }
            Marca nuevaMarca = marcaService.guardar(marca);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaMarca);
        } catch (RuntimeException e) {
            Map<String, String> respuesta = new HashMap<>();
            respuesta.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarMarca(@PathVariable Long id, @Valid @RequestBody Marca marca, BindingResult result) {
        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(err -> errores.put(err.getField(), err.getDefaultMessage()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        Marca marcaActualizada = marcaService.actualizar(id, marca);
        if (marcaActualizada == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Marca no encontrada con ID: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.ok(marcaActualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarMarca(@PathVariable Long id) {
        boolean eliminado = marcaService.eliminar(id);
        if (!eliminado) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "No se puede eliminar. Marca no encontrada");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        Map<String, String> resp = new HashMap<>();
        resp.put("mensaje", "Marca eliminada correctamente");
        return ResponseEntity.ok(resp);
    }
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarPorNombre(@RequestParam String nombre) {
        try {
            List<Marca> marcas = marcaService.buscarPorNombre(nombre);
            return ResponseEntity.ok(marcas);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
