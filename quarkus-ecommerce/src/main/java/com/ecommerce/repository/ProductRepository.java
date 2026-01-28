package com.ecommerce.repository;

import com.ecommerce.model.Product;
import io.quarkus.hibernate.orm.panache.PanacheRepository;

public interface ProductRepository extends PanacheRepository<Product> {
}