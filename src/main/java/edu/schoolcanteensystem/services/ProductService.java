package edu.schoolcanteensystem.services;

import edu.schoolcanteensystem.storage.ProductRepository;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
}
