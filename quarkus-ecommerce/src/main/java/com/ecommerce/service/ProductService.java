package com.ecommerce.service;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProductService {

    @Inject
    ProductRepository productRepository;

    public List<Product> findAll() {
        return productRepository.listAll();
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findByIdOptional(id);
    }

    public Product save(Product product) {
        productRepository.persist(product);
        return product;
    }

    public Product update(Long id, Product product) {
        Product existingProduct = productRepository.findById(id);
        if (existingProduct != null) {
            existingProduct.setName(product.getName());
            existingProduct.setDescription(product.getDescription());
            existingProduct.setPrice(product.getPrice());
            existingProduct.setQuantity(product.getQuantity());
            productRepository.persist(existingProduct);
            return existingProduct;
        }
        return null;
    }

    public boolean delete(Long id) {
        return productRepository.deleteById(id);
    }
}