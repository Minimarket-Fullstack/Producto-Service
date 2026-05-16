package cl.producto_service.Producto.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorDTO {
    private Long id;
    private String rut;
    private String nombre;
    private String email;
    private String telefono;
    private String direccion;
}
