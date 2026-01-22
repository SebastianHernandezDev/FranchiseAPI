package com.sebastian.franchiseapi.service;

import com.sebastian.franchiseapi.model.Product;
import com.sebastian.franchiseapi.model.ProductWithBranchDTO;
import com.sebastian.franchiseapi.repository.BranchRepository;
import com.sebastian.franchiseapi.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    // Crear producto
    public Mono<Product> createProduct(Product product) {
        return productRepository.save(product);
    }

    // Obtener producto por id
    public Mono<Product> getProduct(String id) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(
                        new IllegalArgumentException("Product not found")
                ));
    }

    // Obtener productos por sucursal
    public Flux<Product> getProductsByBranch(String branchId) {
        return productRepository.findByBranchId(branchId);
    }

    // Producto con mayor stock por sucursal (orden en BD)
    public Mono<Product> getTopProductByBranch(String branchId) {
        return productRepository.findByBranchIdOrderByStockDesc(branchId)
                .next()
                .switchIfEmpty(Mono.error(
                        new IllegalArgumentException("No products found for branch")
                ));
    }

    // Eliminar producto
    public Mono<Boolean> deleteProduct(String id) {
        return productRepository.findById(id)
                .flatMap(product ->
                        productRepository.delete(product).thenReturn(true)
                )
                .defaultIfEmpty(false);
    }


    // Actualizar stock
    public Mono<Product> updateProductStock(String productId, int newStock) {
        return productRepository.findById(productId)
                .switchIfEmpty(Mono.error(
                        new IllegalArgumentException("Product not found")
                ))
                .map(product -> {
                    product.setStock(newStock);
                    return product;
                })
                .flatMap(productRepository::save);
    }

    // Actualizar nombre
    public Mono<Product> updateProductName(String productId, String newName) {
        return productRepository.findById(productId)
                .switchIfEmpty(Mono.error(
                        new IllegalArgumentException("Product not found")
                ))
                .map(product -> {
                    product.setName(newName);
                    return product;
                })
                .flatMap(productRepository::save);
    }

    // Productos con mayor stock por sucursal para una franquicia
    public Flux<ProductWithBranchDTO> getTopProductsByBranchForFranchise(String franchiseId) {
        return branchRepository.findByFranchiseId(franchiseId)
                .switchIfEmpty(Mono.error(
                        new IllegalArgumentException("Franchise has no branches")
                ))
                .flatMap(branch ->
                        productRepository.findByBranchIdOrderByStockDesc(branch.getId())
                                .next()
                                .map(product -> new ProductWithBranchDTO(
                                        product.getId(),
                                        product.getName(),
                                        product.getStock(),
                                        branch.getId(),
                                        branch.getName()
                                ))
                );
    }
}
