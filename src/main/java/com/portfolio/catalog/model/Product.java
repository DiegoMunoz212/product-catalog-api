package com.portfolio.catalog.model;

// Importaciones de Jakarta Persistence (JPA) - para mapear la clase a la base de datos
import jakarta.persistence.*;
// Importaciones de Lombok - para generar código automáticamente
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;    // Para manejar precios con decimales exactos (nunca uses double para dinero)
import java.time.LocalDateTime; // Para fechas y horas sin zona horaria

// @Data genera automáticamente: getters, setters, toString, equals y hashCode
// Sin Lombok tendrías que escribir ~50 líneas extra de código repetitivo
@Data

// @Builder permite crear objetos con un patrón fluido:
// Product.builder().name("iPhone").price(999).build()
// En lugar de: Product p = new Product(); p.setName("iPhone"); p.setPrice(999);
@Builder

// @NoArgsConstructor genera un constructor vacío: new Product()
// JPA lo necesita obligatoriamente para poder crear instancias internamente
@NoArgsConstructor

// @AllArgsConstructor genera un constructor con todos los campos
// Lo necesita @Builder para funcionar correctamente
@AllArgsConstructor

// @Entity le dice a Spring/JPA que esta clase representa una tabla en la base de datos
@Entity

// @Table define el nombre exacto de la tabla en PostgreSQL
// Si no lo pones, JPA usa el nombre de la clase en minúsculas
@Table(name = "products")
public class Product {

    // @Id marca este campo como la llave primaria de la tabla
    @Id

    // @GeneratedValue hace que el ID se genere automáticamente
    // IDENTITY significa que PostgreSQL lo autoincrementa: 1, 2, 3, 4...
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column(nullable = false) significa que este campo NO puede ser null en la BD
    // Es equivalente a NOT NULL en SQL
    @Column(nullable = false)
    private String name;

    // length = 1000 aumenta el límite de caracteres (por defecto es 255)
    // Útil para descripciones largas
    @Column(length = 1000)
    private String description;

    // BigDecimal es el tipo correcto para precios
    // double y float tienen errores de redondeo (ej: 0.1 + 0.2 = 0.30000000000000004)
    @Column(nullable = false)
    private BigDecimal price;

    // Integer para el stock (número entero, no decimal)
    @Column(nullable = false)
    private Integer stock;

    // Categoría del producto: "electronics", "clothing", etc.
    @Column(nullable = false)
    private String category;

    // @Column(name = "image_url") mapea este campo Java a la columna "image_url" en la BD
    // En Java usamos camelCase (imageUrl), en BD usamos snake_case (image_url)
    @Column(name = "image_url")
    private String imageUrl;

    // Fecha de creación del producto - se asigna automáticamente al crear
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Fecha de última actualización - se actualiza automáticamente al modificar
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // @PrePersist ejecuta este método automáticamente ANTES de insertar en la BD
    // Así nunca se te olvida asignar las fechas manualmente
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now(); // Fecha actual al crear
        updatedAt = LocalDateTime.now(); // También se inicializa al crear
    }

    // @PreUpdate ejecuta este método automáticamente ANTES de actualizar en la BD
    // Cada vez que modificas un producto, updatedAt se actualiza solo
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now(); // Fecha actual al modificar
    }
}