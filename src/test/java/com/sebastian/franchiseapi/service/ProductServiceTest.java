package com.sebastian.franchiseapi.service;

import com.sebastian.franchiseapi.model.Branch;
import com.sebastian.franchiseapi.model.Product;
import com.sebastian.franchiseapi.model.ProductWithBranchDTO;
import com.sebastian.franchiseapi.repository.BranchRepository;
import com.sebastian.franchiseapi.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BranchRepository branchRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void testCreateProduct() {
        Product product = new Product("1", "Café", 10, "branch1");

        Mockito.when(productRepository.save(product))
                .thenReturn(Mono.just(product));

        StepVerifier.create(productService.createProduct(product))
                .expectNext(product)
                .verifyComplete();
    }

    @Test
    void testGetProduct() {
        Product product = new Product("1", "Café", 10, "branch1");

        Mockito.when(productRepository.findById("1"))
                .thenReturn(Mono.just(product));

        StepVerifier.create(productService.getProduct("1"))
                .expectNext(product)
                .verifyComplete();
    }

    @Test
    void testGetProductsByBranch() {
        Product p1 = new Product("1", "Café", 10, "branch1");
        Product p2 = new Product("2", "Chocolate", 5, "branch1");

        Mockito.when(productRepository.findByBranchId("branch1"))
                .thenReturn(Flux.just(p1, p2));

        StepVerifier.create(productService.getProductsByBranch("branch1"))
                .expectNext(p1)
                .expectNext(p2)
                .verifyComplete();
    }

    @Test
    void testGetTopProductByBranch() {
        Product p1 = new Product("1", "Café", 10, "branch1");
        Product p2 = new Product("2", "Chocolate", 25, "branch1");

        Mockito.when(productRepository.findByBranchId("branch1"))
                .thenReturn(Flux.just(p1, p2));

        StepVerifier.create(productService.getTopProductByBranch("branch1"))
                .expectNext(p2) // el de mayor stock
                .verifyComplete();
    }

    @Test
    void testDeleteProduct() {
        Mockito.when(productRepository.deleteById("1"))
                .thenReturn(Mono.empty());

        StepVerifier.create(productService.deleteProduct("1"))
                .verifyComplete();
    }

    @Test
    void testUpdateProductStock() {
        Product existing = new Product("1", "Café", 10, "branch1");
        Product updated = new Product("1", "Café", 25, "branch1");

        Mockito.when(productRepository.findById("1"))
                .thenReturn(Mono.just(existing));

        Mockito.when(productRepository.save(Mockito.any(Product.class)))
                .thenReturn(Mono.just(updated));

        StepVerifier.create(productService.updateProductStock("1", 25))
                .expectNextMatches(p -> p.getId().equals("1") && p.getStock() == 25)
                .verifyComplete();
    }

    @Test
    void testUpdateProductName() {
        Product existing = new Product("1", "Café", 10, "branch1");
        Product updated = new Product("1", "Café Premium", 10, "branch1");

        Mockito.when(productRepository.findById("1"))
                .thenReturn(Mono.just(existing));

        Mockito.when(productRepository.save(Mockito.any(Product.class)))
                .thenReturn(Mono.just(updated));

        StepVerifier.create(productService.updateProductName("1", "Café Premium"))
                .expectNextMatches(p -> p.getId().equals("1") && p.getName().equals("Café Premium"))
                .verifyComplete();
    }

    @Test
    void testGetTopProductsByBranchForFranchise() {
        Branch branch1 = new Branch("branch1", "Sucursal Norte", "franchise1");
        Branch branch2 = new Branch("branch2", "Sucursal Sur", "franchise1");
        
        Product p1 = new Product("1", "Producto A", 10, "branch1");
        Product p2 = new Product("2", "Producto B", 25, "branch1");
        Product p3 = new Product("3", "Producto C", 30, "branch2");

        Mockito.when(branchRepository.findByFranchiseId("franchise1"))
                .thenReturn(Flux.just(branch1, branch2));

        Mockito.when(productRepository.findByBranchId("branch1"))
                .thenReturn(Flux.just(p1, p2));

        Mockito.when(productRepository.findByBranchId("branch2"))
                .thenReturn(Flux.just(p3));

        StepVerifier.create(productService.getTopProductsByBranchForFranchise("franchise1"))
                .expectNextMatches(dto -> 
                    dto.getBranchId().equals("branch1") && 
                    dto.getProductName().equals("Producto B") &&
                    dto.getStock() == 25)
                .expectNextMatches(dto -> 
                    dto.getBranchId().equals("branch2") && 
                    dto.getProductName().equals("Producto C") &&
                    dto.getStock() == 30)
                .verifyComplete();
    }
}
