package edu.schoolcanteensystem;

import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.models.ProductVariant;
import edu.schoolcanteensystem.storage.ProductRepository;
import edu.schoolcanteensystem.storage.ProductVariantRepository;

import java.util.List;

public class Main {
    static void main(String[] args) {
        ProductRepository productRepository = new ProductRepository();
        ProductVariantRepository productVariantRepository = new ProductVariantRepository();

        System.out.println("Hello World");
    }
}
