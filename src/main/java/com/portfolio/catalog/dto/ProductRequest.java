package com.portfolio.catalog.dto;

// Lombok - genera getters, setters, toString, equals automáticamente
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Jakarta Validation - para validar los datos que llegan en la petición
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

// DTO = Data Transfer Object
// Esta clase representa los datos que el CLIENTE envía a la API
// Es diferente al Model (Product) porque:
// - No tiene ID (el cliente no decide el ID, lo genera la BD)
// - No tiene fechas (se generan automáticamente)
// - Tiene validaciones de entrada
// - Protege campos internos que el cliente no debe modificar
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {

    // @NotBlank valida que el campo no sea null ni vacío ni espacios en blanco
    // message = define el mensaje de error que devuelve la API si falla la validación
    @NotBlank(message = "Name is required")
    // @Size limita la longitud del texto
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    // La descripción es opcional (no tiene @NotBlank)
    // pero si viene, no puede superar 1000 caracteres
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    // @NotNull valida que el precio no sea null
    // @DecimalMin valida que el precio sea mayor a 0
    // inclusive = false significa que 0.00 NO es válido, debe ser mayor estricto
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    // @NotNull valida que el stock no sea null
    // @Min valida que el stock sea mínimo 0 (no puede ser negativo)
    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;

    // @NotBlank valida que la categoría no sea null ni vacía
    @NotBlank(message = "Category is required")
    private String category;

    // La URL de la imagen es opcional
    // Si viene, validamos que tenga formato de URL válida
    @Pattern(
            regexp = "^(https?://).+",
            message = "Image URL must start with http:// or https://"
    )
    private String imageUrl;
}