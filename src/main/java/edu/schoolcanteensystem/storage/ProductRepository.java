package edu.schoolcanteensystem.storage;

import edu.schoolcanteensystem.models.Product;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

//This class focuses on editing the product.csv and lets the administrators and staffs have CRUD operations.

public class ProductRepository {

    private static final Path filePath = Path.of("data", "product.csv");


    public List<Product> readProductsList() { //Reads all data inside Product.csv
        List<Product> products = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return products;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            reader.readLine(); // Skip header row

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] data = line.split(",");

                if (data.length != 6) {
                    System.out.println("Invalid product row: " + line);
                    continue;
                }

                try {
                    String id = data[0].trim();
                    String name = data[1].trim();
                    String category = data[2].trim();
                    double price = Double.parseDouble(data[3].trim());
                    int stockQuantity = Integer.parseInt(data[4].trim());
                    int minimumStock = Integer.parseInt(data[5].trim());

                    Product product = new Product(id, name, category, price, stockQuantity, minimumStock);
                    products.add(product);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid numeric data in row: " + line);
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid product data in row: " + line + " - " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading product file: " + e.getMessage());
        }
        return products;
    }

    //Finding product by ID
    public Product findProductById(String productId) {
        if (productId == null || productId.isBlank()) {
            return null;
        }
        List<Product> products = readProductsList();
        for (Product p : products) {
            if (p.getProductId() != null && p.getProductId().equalsIgnoreCase(productId.trim())) {
                return p;
            }
        }
        return null;
    }

    //Finding product by Name
    public Product findProductByName(String productName) {
        if (productName == null || productName.isBlank()) {
            return null;
        }
        List<Product> products = readProductsList();
        for (Product p : products) {
            if (p.getProductName() != null && p.getProductName().equalsIgnoreCase(productName.trim())) {
                return p;
            }
        }
        return null;
    }

    //Adding a product
    public boolean addProduct(Product product) {
        //Basic validations
        if (product == null) {
            System.out.println("Product cannot be null!");
            return false;
        }
        if (product.getProductId() == null || product.getProductId().isBlank()) {
            System.out.println("Product ID cannot be null or empty!");
            return false;
        }
        if (product.getProductName() == null || product.getProductName().isBlank()) {
            System.out.println("Product name cannot be null or empty!");
            return false;
        }
        if (product.getCategory() == null || product.getCategory().isBlank()) {
            System.out.println("Category cannot be null or empty!");
            return false;
        }
        if (product.getProductId().contains(",") || product.getProductName().contains(",") || product.getCategory().contains(",")) {
            System.out.println("Product fields cannot contain commas!");
            return false;
        }
        if (product.getPrice() < 0) {
            System.out.println("Price cannot be negative!");
            return false;
        }
        if (product.getStockQuantity() < 0 || product.getMinimumStock() < 0) {
            System.out.println("Stock quantity and minimum stock cannot be negative!");
            return false;
        }

        List<Product> products = readProductsList();
        for (Product p : products) {
            if (p.getProductId() != null && p.getProductId().equalsIgnoreCase(product.getProductId().trim())) {
                System.out.println("Product with ID " + product.getProductId() + " already exists!");
                return false;
            } else if (p.getProductName() != null && p.getProductName().equalsIgnoreCase(product.getProductName().trim())) {
                System.out.println("Product with name \"" + product.getProductName() + "\" already exists!");
                return false;
            }
        }
        products.add(product);
        return saveProduct(products);
    }

    //Updates name, category, price, stockquantity, and minimumstock without changing the ID
    public boolean updateProduct(Product product) {
        if (product == null) {
            System.out.println("Product cannot be null!");
            return false;
        }
        if (product.getProductId() == null || product.getProductId().isBlank()) {
            System.out.println("Product ID cannot be null or empty!");
            return false;
        }
        if (product.getProductName() == null || product.getProductName().isBlank()) {
            System.out.println("Product name cannot be null or empty!");
            return false;
        }
        if (product.getCategory() == null || product.getCategory().isBlank()) {
            System.out.println("Category cannot be null or empty!");
            return false;
        }
        if (product.getProductId().contains(",") || product.getProductName().contains(",") || product.getCategory().contains(",")) {
            System.out.println("Product fields cannot contain commas!");
            return false;
        }
        if (product.getPrice() < 0 || !Double.isFinite(product.getPrice())) {
            System.out.println("Price cannot be negative or a invalid number!");
            return false;
        }
        if (product.getStockQuantity() < 0 || product.getMinimumStock() < 0) {
            System.out.println("Stock quantity and minimum stock cannot be negative!");
            return false;
        }

        List<Product> products = readProductsList();
        for (Product p : products) {
            if (p.getProductId() != null && p.getProductId().equalsIgnoreCase(product.getProductId().trim())) {
                // Check if another product already has the updated name
                for (Product other : products) {
                    if (other.getProductId() != null && !other.getProductId().equalsIgnoreCase(product.getProductId().trim())
                            && other.getProductName() != null && other.getProductName().equalsIgnoreCase(product.getProductName().trim())) {
                        System.out.println("Another product already exists with the name \"" + product.getProductName() + "\"!");
                        return false;
                    }
                }

                p.setProductName(product.getProductName().trim());
                p.setCategory(product.getCategory().trim());
                p.setPrice(product.getPrice());
                p.setStockQuantity(product.getStockQuantity());
                p.setMinimumStock(product.getMinimumStock());

                return saveProduct(products);
            }
        }

        System.out.println("Product not found: " + product.getProductId());
        return false;
    }

    //Saving products inside the product.csv file
    public boolean saveProduct(List<Product> products) {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
                writer.write("productId,productName,category,price,stockQuantity,minimumStock");
                writer.newLine();

                for (Product p : products) {
                    writer.write(p.getProductId() + "," + p.getProductName() + "," + p.getCategory() + "," + p.getPrice() + "," + p.getStockQuantity() + "," + p.getMinimumStock());
                    writer.newLine();
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error writing product file: " + e.getMessage());
            return false;
        }
    }

    //Deleting data inside product.csv and cascading deletion to its variants
    public boolean deleteProduct(String productId) {
        if (productId == null || productId.isBlank()) {
            System.out.println("Product ID cannot be null or empty!");
            return false;
        }

        List<Product> products = readProductsList();
        Iterator<Product> iterator = products.iterator();
        boolean found = false;

        while (iterator.hasNext()) {
            Product p = iterator.next();
            if (p.getProductId() != null && p.getProductId().equalsIgnoreCase(productId.trim())) {
                iterator.remove();
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("Product not found: " + productId);
            return false;
        }

        boolean saved = saveProduct(products);
        if (!saved) {
            return false;
        }
        ProductVariantRepository variantRepo = new ProductVariantRepository();
        if (!variantRepo.deleteProductVariantsByProductId(productId)) {
            System.out.println("Warning: Product deleted, but its variants could not be removed!");
            return false;
        }
        return true;
    }
}
