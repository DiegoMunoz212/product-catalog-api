package com.portfolio.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// ProductResponse representa los datos que la API DEVUELVE al cliente
// Es diferente a ProductRequest porque:
// - SÍ tiene ID (el cliente necesita saber el ID para futuras peticiones)
// - SÍ tiene fechas (el cliente puede ver cuándo se creó/actualizó)
// - NO tiene validaciones (aquí no validamos, solo enviamos datos)
// Serializable es necesario para que Redis pueda guardar este objeto en cache
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse implements Serializable {

    // serialVersionUID es un identificador de versión para la serialización
    // Si cambias la clase, cambia este número para evitar conflictos con cache viejo
    private static final long serialVersionUID = 1L;

    // El ID que generó la base de datos
    private Long id;

    private String name;

    private String description;

    // BigDecimal también es Serializable por defecto
    private BigDecimal price;

    private Integer stock;

    private String category;

    private String imageUrl;

    // Fechas que el cliente puede ver pero no modificar
    // LocalDateTime también es Serializable por defecto
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}