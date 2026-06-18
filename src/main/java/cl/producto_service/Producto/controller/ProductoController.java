package cl.producto_service.Producto.controller;

import cl.producto_service.Producto.dto.ProductoRequestDTO;
import cl.producto_service.Producto.dto.ProductoResponseDTO;
import cl.producto_service.Producto.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping({"/api/v1/productos", "/api/productos"})
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Value("${proveedor.service.url}")
    private String proveedorServiceUrl;

    @Value("${proveedor.public.url:${proveedor.service.url}}")
    private String proveedorPublicUrl;

    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponseDTO>>> listarProductos() {
        List<EntityModel<ProductoResponseDTO>> productos = productoService.obtenerTodos()
                .stream()
                .map(this::agregarLinksProducto)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<ProductoResponseDTO>> respuesta = CollectionModel.of(productos);
        respuesta.add(linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel());
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<ProductoResponseDTO>> buscarProductoPorId(@PathVariable Long id) {
        ProductoResponseDTO producto = productoService.buscarPorId(id);
        return ResponseEntity.ok(agregarLinksProducto(producto));
    }

    @PostMapping
    public ResponseEntity<?> guardarProducto(@Valid @RequestBody ProductoRequestDTO productoDTO) {
        ProductoResponseDTO newProducto = productoService.guardar(productoDTO);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Producto creado exitosamente");
        respuesta.put("producto", agregarLinksProducto(newProducto));

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarProducto(@PathVariable Long id,
                                                @Valid @RequestBody ProductoRequestDTO productoDTO) {
        ProductoResponseDTO productoUpdate = productoService.actualizar(id, productoDTO);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Producto actualizado exitosamente");
        respuesta.put("producto", agregarLinksProducto(productoUpdate));

        return ResponseEntity.ok(respuesta);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarProducto(@PathVariable Long id) {
        boolean eliminado = productoService.eliminar(id);

        if (!eliminado) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "No se puede eliminar. Producto no encontrado");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        Map<String, String> resp = new HashMap<>();
        resp.put("mensaje", "Producto eliminado correctamente");
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/buscar")
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponseDTO>>> buscarPorNombre(@RequestParam String nombre) {
        List<EntityModel<ProductoResponseDTO>> productos = productoService.buscarPorNombre(nombre)
                .stream()
                .map(this::agregarLinksProducto)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<ProductoResponseDTO>> respuesta = CollectionModel.of(productos);
        respuesta.add(linkTo(methodOn(ProductoController.class).buscarPorNombre(nombre)).withSelfRel());
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponseDTO>>> buscarPorCategoria(@PathVariable Long categoriaId) {
        List<EntityModel<ProductoResponseDTO>> productos = productoService.buscarPorCategoria(categoriaId)
                .stream()
                .map(this::agregarLinksProducto)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<ProductoResponseDTO>> respuesta = CollectionModel.of(productos);
        respuesta.add(linkTo(methodOn(ProductoController.class).buscarPorCategoria(categoriaId)).withSelfRel());
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/fecha")
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponseDTO>>> buscarPorFecha(@RequestParam LocalDate fecha) {
        List<EntityModel<ProductoResponseDTO>> productos = productoService.buscarPorFechaIngreso(fecha)
                .stream()
                .map(this::agregarLinksProducto)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<ProductoResponseDTO>> respuesta = CollectionModel.of(productos);
        respuesta.add(linkTo(methodOn(ProductoController.class).buscarPorFecha(fecha)).withSelfRel());
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/vencimiento")
    public ResponseEntity<CollectionModel<EntityModel<ProductoResponseDTO>>> buscarVencimiento(@RequestParam LocalDate fecha) {
        List<EntityModel<ProductoResponseDTO>> productos = productoService.buscarPorVencimientoAntesDe(fecha)
                .stream()
                .map(this::agregarLinksProducto)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<ProductoResponseDTO>> respuesta = CollectionModel.of(productos);
        respuesta.add(linkTo(methodOn(ProductoController.class).buscarVencimiento(fecha)).withSelfRel());
        return ResponseEntity.ok(respuesta);
    }

    private EntityModel<ProductoResponseDTO> agregarLinksProducto(ProductoResponseDTO producto) {
        EntityModel<ProductoResponseDTO> model = EntityModel.of(producto);

        if (producto.getId() != null) {
            model.add(linkTo(methodOn(ProductoController.class).buscarProductoPorId(producto.getId())).withSelfRel());
        }

        model.add(linkTo(methodOn(ProductoController.class).listarProductos()).withRel("productos"));

        if (producto.getProveedorId() != null) {
            model.add(Link.of(proveedorPublicUrl + "/" + producto.getProveedorId()).withRel("proveedor"));
        }

        return model;
    }
}
