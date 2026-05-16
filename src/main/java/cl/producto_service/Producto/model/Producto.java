package cl.producto_service.Producto.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "productos")
@Entity
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "La descripción del producto es obligatoria")
    @Size(max = 200, message = "La descripción no puede exceder los 200 caracteres")
    @Column(nullable = false, length = 200)
    private String descripcion;

    @NotNull(message = "El precio no puede ser nulo")
    @Positive(message = "El precio debe ser mayor a cero")
    @DecimalMin(value = "0.01", message = "El precio mínimo es 0.01")
    @Column(nullable = false)
    private BigDecimal precio;

    @NotNull(message = "La fecha de ingreso es obligatoria")
    @PastOrPresent(message = "La fecha de ingreso no puede ser una fecha futura")
    @Column(nullable = false)
    private LocalDate fechaIngreso;

    @Future(message = "La fecha de vencimiento debe ser una fecha futura (mañana en adelante)")
    @Column(nullable = false)
    private LocalDate fechaVencimiento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    @NotNull(message = "La categoría es obligatoria")
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "marca_id", nullable = false)
    @NotNull(message = "La marca es obligatoria")
    private Marca marca;

    @NotNull(message = "El proveedor es obligatorio")
    @Column(name = "proveedor_id", nullable = false)
    private Long proveedorId;
}
