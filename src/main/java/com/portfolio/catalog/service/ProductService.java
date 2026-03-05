package com.portfolio.catalog.service;

import com.portfolio.catalog.dto.ProductRequest;
import com.portfolio.catalog.dto.ProductResponse;
import com.portfolio.catalog.exception.ProductNotFoundException;
import com.portfolio.catalog.model.Product;
import com.portfolio.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

// @Service le dice a Spring que esta clase contiene lógica de negocio
// Spring la registra automáticamente y la inyecta donde se necesite
@Service

// @RequiredArgsConstructor de Lombok genera el constructor con los campos final
// Es la forma recomendada de inyectar dependencias en Spring (inyección por constructor)
@RequiredArgsConstructor
public class ProductService {

    // final = obligatorio en el constructor = Spring lo inyecta automáticamente
    // No necesitas @Autowired gracias a @RequiredArgsConstructor
    private final ProductRepository productRepository;

    // @Cacheable guarda el resultado en Redis la primera vez
    // Las siguientes llamadas con los mismos parámetros devuelven el resultado de Redis
    // sin consultar la base de datos - mucho más rápido
    // value = nombre del cache, key = clave única por combinación de parámetros
    public Page<ProductResponse> searchProducts(
            String name,
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable) {

        // Llama al repository con los filtros y convierte cada Product a ProductResponse
        return productRepository
                .searchProducts(name, category, minPrice, maxPrice, pageable)
                .map(this::toResponse); // this::toResponse es una referencia al método de abajo
    }

    // Busca un producto por ID
    // Si no existe lanza una excepción personalizada (la crearemos después)
    //@Cacheable(value = "products", key = "#id")
    public ProductResponse getById(Long id) {
        Product product = productRepository.findById(id)
                // orElseThrow lanza excepción si el Optional está vacío (producto no encontrado)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));
        return toResponse(product);
    }

    // @Transactional garantiza que si algo falla, la operación se revierte completa
    // Es importante en operaciones que modifican la base de datos
    @Transactional
    public ProductResponse create(ProductRequest request) {
        // Convierte el DTO (ProductRequest) a entidad (Product)
        Product product = toEntity(request);
        // Guarda en la base de datos y devuelve el producto con ID generado
        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    @Transactional
    // @CacheEvict elimina el cache cuando se actualiza un producto
    // Así el cache no devuelve datos desactualizados
    // allEntries = true limpia todo el cache de "products"
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse update(Long id, ProductRequest request) {
        // Primero verifica que el producto existe
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        // Actualiza los campos con los nuevos valores
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());

        // save() actualiza porque el producto ya tiene ID
        Product updated = productRepository.save(product);
        return toResponse(updated);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public void delete(Long id) {
        // Verifica que existe antes de eliminar
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    // Método privado que convierte Product (entidad) → ProductResponse (DTO)
    // Se usa en todos los métodos de arriba con this::toResponse
    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory())
                .imageUrl(product.getImageUrl())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    // Método privado que convierte ProductRequest (DTO) → Product (entidad)
    // Se usa al crear un producto nuevo
    private Product toEntity(ProductRequest request) {
        return Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .category(request.getCategory())
                .imageUrl(request.getImageUrl())
                .build();
    }
}