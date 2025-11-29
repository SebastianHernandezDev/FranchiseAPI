package com.sebastian.franchiseapi.repository;

import com.sebastian.franchiseapi.model.Product;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface ProductRepository extends ReactiveMongoRepository<Product, String> {

    // Trae todos los productos por sucursal
    Flux<Product> findByBranchId(String branchId);
}
