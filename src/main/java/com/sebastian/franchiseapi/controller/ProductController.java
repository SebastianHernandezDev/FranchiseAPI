package com.sebastian.franchiseapi.controller;

import com.sebastian.franchiseapi.model.Product;
import com.sebastian.franchiseapi.model.ProductWithBranchDTO;
import com.sebastian.franchiseapi.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public Mono<Product> createProduct(@RequestBody Product product) {
        return productService.createProduct(product);
    }

    @GetMapping("/{id}")
    public Mono<Product> getProduct(@PathVariable String id) {
        return productService.getProduct(id);
    }

    // 3. Obtener todos los productos por sucursal
    @GetMapping("/branch/{branchId}")
    public Flux<Product> getProductsByBranch(@PathVariable String branchId) {
        return productService.getProductsByBranch(branchId);
    }

    // 4. Producto con mayor stock por sucursal
    @GetMapping("/branch/{branchId}/top")
    public Mono<Product> getTopProductByBranch(@PathVariable String branchId) {
        return productService.getTopProductByBranch(branchId);
    }

    // 5. Eliminar producto
    @DeleteMapping("/{id}")
    public Mono<Void> deleteProduct(@PathVariable String id) {
        return productService.deleteProduct(id);
    }

    // Requisito #6: Modificar stock de un producto
    @PutMapping("/{id}/stock")
    public Mono<Product> updateProductStock(
            @PathVariable String id,
            @RequestParam int stock) {
        return productService.updateProductStock(id, stock);
    }

    // Bonus: Actualizar nombre del producto
    @PutMapping("/{id}/name")
    public Mono<Product> updateProductName(
            @PathVariable String id,
            @RequestParam String name) {
        return productService.updateProductName(id, name);
    }

    // Requisito #7: Productos con mayor stock por sucursal para una franquicia
    @GetMapping("/franchise/{franchiseId}/top-by-branch")
    public Flux<ProductWithBranchDTO> getTopProductsByBranchForFranchise(@PathVariable String franchiseId) {
        return productService.getTopProductsByBranchForFranchise(franchiseId);
    }
}
