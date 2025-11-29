package com.sebastian.franchiseapi.service;

import com.sebastian.franchiseapi.model.Branch;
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

    public Mono<Product> createProduct(Product product) {
        return productRepository.save(product);
    }

    public Mono<Product> getProduct(String id) {
        return productRepository.findById(id);
    }

    public Flux<Product> getProductsByBranch(String branchId) {
        return productRepository.findByBranchId(branchId);
    }

    public Mono<Product> getTopProductByBranch(String branchId) {
        return productRepository.findByBranchId(branchId)
                .sort((p1, p2) -> Integer.compare(p2.getStock(), p1.getStock()))
                .next();
    }

    public Mono<Void> deleteProduct(String id) {
        return productRepository.deleteById(id);
    }

    public Mono<Product> updateProductStock(String productId, int newStock) {
        return productRepository.findById(productId)
                .flatMap(product -> {
                    product.setStock(newStock);
                    return productRepository.save(product);
                });
    }

    public Mono<Product> updateProductName(String productId, String newName) {
        return productRepository.findById(productId)
                .flatMap(product -> {
                    product.setName(newName);
                    return productRepository.save(product);
                });
    }

    // Requisito #7: Productos con mayor stock por sucursal para una franquicia
    public Flux<ProductWithBranchDTO> getTopProductsByBranchForFranchise(String franchiseId) {
        return branchRepository.findByFranchiseId(franchiseId)
                .flatMap(branch -> 
                    getTopProductByBranch(branch.getId())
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
