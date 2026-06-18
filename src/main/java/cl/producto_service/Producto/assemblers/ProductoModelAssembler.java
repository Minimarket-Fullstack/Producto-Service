package cl.producto_service.Producto.assemblers;

import cl.producto_service.Producto.controller.ProductoControllerV2;
import cl.producto_service.Producto.dto.ProductoResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class ProductoModelAssembler implements RepresentationModelAssembler<ProductoResponseDTO, EntityModel<ProductoResponseDTO>> {

    @Value("${proveedor.service.url}")
    private String proveedorServiceUrl;

    @Value("${proveedor.public.url:${proveedor.service.url}}")
    private String proveedorPublicUrl;

    @Override
    public EntityModel<ProductoResponseDTO> toModel(ProductoResponseDTO producto) {
        EntityModel<ProductoResponseDTO> model = EntityModel.of(producto,
                linkTo(methodOn(ProductoControllerV2.class).buscarProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoControllerV2.class).listarProductos()).withRel("productos"),
                linkTo(methodOn(ProductoControllerV2.class).buscarPorCategoria(producto.getCategoriaId())).withRel("productos-por-categoria"));

        if (producto.getProveedorId() != null) {
            model.add(Link.of(proveedorPublicUrl + "/" + producto.getProveedorId()).withRel("proveedor"));
        }

        return model;
    }
}
