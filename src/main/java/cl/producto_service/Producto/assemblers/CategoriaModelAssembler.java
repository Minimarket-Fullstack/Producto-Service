package cl.producto_service.Producto.assemblers;

import cl.producto_service.Producto.controller.CategoriaControllerV2;
import cl.producto_service.Producto.model.Categoria;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class CategoriaModelAssembler implements RepresentationModelAssembler<Categoria, EntityModel<Categoria>> {

    @Override
    public EntityModel<Categoria> toModel(Categoria categoria) {
        return EntityModel.of(categoria,
                linkTo(methodOn(CategoriaControllerV2.class).buscarPorId(categoria.getId())).withSelfRel(),
                linkTo(methodOn(CategoriaControllerV2.class).listarCategorias()).withRel("categorias"),
                linkTo(methodOn(CategoriaControllerV2.class).buscarPorNombre(categoria.getNombre())).withRel("categorias-por-nombre"));
    }
}
