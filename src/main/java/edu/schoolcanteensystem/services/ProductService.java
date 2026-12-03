package edu.schoolcanteensystem.services;

import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.storage.ProductRepository;

import java.util.ArrayList;
import java.util.List;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    public boolean addProduct(Product product) { //Adding product
        return productRepository.addProduct(product);
    }
    public List<Product> getAllProducts() { //Retrieves all products
        return productRepository.readProductsList();
    }
    public Product getProductbyId(String productId) { //Retrieves an individual product by its ID
        return productRepository.findProductById(productId);
    }
    public Product getProductByName(String productName) { //Searches product by name
        return productRepository.findProductByName(productName);
    }
    public boolean updateProduct(Product product) { //Update product
        return productRepository.updateProduct(product);
    }
    public boolean deleteProduct(String productId) { //Deletes product
        return productRepository.deleteProduct(productId);
    }
    public List<Product> searchProducts(String keyword) { //Searches for product
        List<Product> results = new ArrayList<>();
        if (keyword == null || keyword.isBlank()) {
            return results;
        }
        for (Product product : productRepository.readProductsList()) {
            if (product.getProductName().toLowerCase().contains(keyword.trim().toLowerCase())) {
                results.add(product);
            }
        }
        return results;
    }
}
