package com.portfolio.catalog.repository;

import com.portfolio.catalog.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

// JpaRepository es una interfaz de Spring Data JPA
// Al extenderla obtienes GRATIS todos estos métodos sin escribir nada:
// save(), findById(), findAll(), deleteById(), count(), existsById()...
// Los parámetros son: <TipoDeEntidad, TipoDelId>
// Product = la entidad que maneja este repository
// Long = el tipo del ID de Product
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Spring Data JPA genera el SQL automáticamente leyendo el nombre del método
    // findBy + Category = WHERE category = ?
    // Page = resultado paginado (no trae todos los productos de golpe)
    // Pageable = recibe el número de página y cantidad de resultados
    Page<Product> findByCategory(String category, Pageable pageable);

    // Búsqueda por nombre ignorando mayúsculas/minúsculas
    // Containing = LIKE '%name%' en SQL
    // IgnoreCase = sin importar si es mayúscula o minúscula
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // @Query permite escribir consultas personalizadas en JPQL (similar a SQL)
    // JPQL usa nombres de clases Java (Product) en lugar de nombres de tablas (products)
    // :name, :category, :minPrice, :maxPrice son parámetros que se inyectan con @Param
    @Query("SELECT p FROM Product p WHERE " +
            "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:name AS string), '%'))) AND " +
            "(:category IS NULL OR p.category = :category) AND " +
            "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR p.price <= :maxPrice)")
    Page<Product> searchProducts(
            // @Param conecta el parámetro del método con el :name de la consulta
            @Param("name") String name,
            @Param("category") String category,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );
}