package edu.schoolcanteensystem.storage;

import edu.schoolcanteensystem.models.ProductVariant;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

//This class focuses on editing the product_variants.csv and lets the administrators and staffs have CRUD operations.
public class ProductVariantRepository {

    private static final Path filePath = Paths.get("data", "product_variants.csv");

    public List<ProductVariant> readProductVariants() { //Reads all data inside product_variants.csv
        List<ProductVariant> productVariants = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return productVariants;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            reader.readLine(); // Skip header row

            while ((line = reader.readLine()) != null) { //Reads each row in the csv
                if (line.isBlank()) {
                    continue;
                }
                String[] data = line.split(",");

                if (data.length != 4) {
                    System.out.println("Invalid product variant row: " + line);
                    continue;
                }
                try {
                    String variantId = data[0].trim();
                    String productId = data[1].trim();
                    String variantName = data[2].trim();
                    double price = Double.parseDouble(data[3].trim());

                    ProductVariant product = new ProductVariant(variantId, productId, variantName, price);
                    productVariants.add(product);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid numeric data in variant row: " + line);
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid product variant data in row: " + line + " - " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading product variants file: " + e.getMessage());
        }
        return productVariants;
    }

    //Finding Product Variant by variant id
    public ProductVariant findProductVariantByVariantId(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        List<ProductVariant> productVariants = readProductVariants();

        for (ProductVariant pv : productVariants) {
            if (pv.getVariantId() != null && pv.getVariantId().equalsIgnoreCase(id.trim())) {
                return pv;
            }
        }
        return null;
    }

    //Find variants by product id
    public List<ProductVariant> findProductVariantsByProductId(String productId) {
        if (productId == null || productId.isBlank()) {
            System.out.println("Product ID cannot be null or empty.");
            return new ArrayList<>();
        }

        List<ProductVariant> productVariants = readProductVariants();

        List<ProductVariant> matchingVariants = new ArrayList<>();
        for (ProductVariant pv : productVariants) {
            if (pv.getProductId() != null && pv.getProductId().equalsIgnoreCase(productId.trim())) {
                matchingVariants.add(pv);
            }
        }
        return matchingVariants;
    }

    //Add new variant
    public boolean addProductVariant(ProductVariant variant) {
        //In-memory validations before doing any file I/O
        if (variant == null) {
            System.out.println("Product Variant cannot be null.");
            return false;
        }
        if (variant.getVariantId() == null || variant.getVariantId().isBlank()) {
            System.out.println("Variant ID cannot be null or empty.");
            return false;
        }
        if (variant.getProductId() == null || variant.getProductId().isBlank()) {
            System.out.println("Product ID cannot be null or empty.");
            return false;
        }
        if (variant.getVariantName() == null || variant.getVariantName().isBlank()) {
            System.out.println("Variant name cannot be null or empty.");
            return false;
        }
        if (variant.getVariantId().contains(",") || variant.getProductId().contains(",") || variant.getVariantName().contains(",")) {
            System.out.println("Variant fields cannot contain commas.");
            return false;
        }
        if (variant.getPrice() < 0 || !Double.isFinite(variant.getPrice())) {
            System.out.println("Price cannot be negative and must be a finite.");
            return false;
        }

        //Check if parent product exists
        ProductRepository pr = new ProductRepository();
        if (pr.findProductById(variant.getProductId().trim()) == null) {
            System.out.println("Parent product does not exist: " + variant.getProductId());
            return false;
        }

        List<ProductVariant> productVariants = readProductVariants();
        for (ProductVariant pv : productVariants) {
            if (pv.getVariantId() != null && pv.getVariantId().equalsIgnoreCase(variant.getVariantId().trim())) {
                System.out.println("Product variant ID already exists: " + variant.getVariantId());
                return false;
            } else if (pv.getProductId() != null && pv.getProductId().equalsIgnoreCase(variant.getProductId().trim())
                    && pv.getVariantName() != null && pv.getVariantName().equalsIgnoreCase(variant.getVariantName().trim())) {
                System.out.println("Product variant already exists under this product: " + variant.getVariantName());
                return false;
            }
        }

        productVariants.add(variant);
        return saveProductVariants(productVariants);
    }

    //Save product variants inside product_variants.csv
    public boolean saveProductVariants(List<ProductVariant> productVariants) {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
                writer.write("variantId,productId,variantName,unitPrice");
                writer.newLine();

                for (ProductVariant pv : productVariants) {
                    writer.write(pv.getVariantId() + "," + pv.getProductId() + "," + pv.getVariantName() + "," + pv.getPrice());
                    writer.newLine();
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error writing product variants file: " + e.getMessage());
            return false;
        }
    }

    //Updating product variant
    public boolean updateProductVariant(ProductVariant variant) {
        if (variant == null) {
            System.out.println("Product variant is null.");
            return false;
        }
        if (variant.getVariantId() == null || variant.getVariantId().isBlank()) {
            System.out.println("Variant ID cannot be null or empty.");
            return false;
        }
        if (variant.getProductId() == null || variant.getProductId().isBlank()) {
            System.out.println("Product ID cannot be null or empty.");
            return false;
        }
        if (variant.getVariantName() == null || variant.getVariantName().isBlank()) {
            System.out.println("Variant name is null or empty.");
            return false;
        }
        if (variant.getVariantId().contains(",") || variant.getProductId().contains(",") || variant.getVariantName().contains(",")) {
            System.out.println("Variant fields cannot contain commas.");
            return false;
        }
        if (variant.getPrice() < 0 || !Double.isFinite(variant.getPrice())) {
            System.out.println("Price cannot be negative or be an invalid integer!");
            return false;
        }

        List<ProductVariant> productVariants = readProductVariants();
        for (ProductVariant pv : productVariants) {
            if (pv.getVariantId() != null && pv.getVariantId().equalsIgnoreCase(variant.getVariantId().trim())) {
                //Prevents change of the parent product when updating
                if (pv.getProductId() != null && !pv.getProductId().equalsIgnoreCase(variant.getProductId().trim())) {
                    System.out.println("Cannot change the parent product of a variant.");
                    return false;
                }

                for (ProductVariant other : productVariants) {
                    if (other.getVariantId() != null && other.getVariantId().equalsIgnoreCase(variant.getVariantId().trim())) {
                        continue;
                    }
                    if (variant.getProductId().trim().equalsIgnoreCase(other.getProductId())
                            && variant.getVariantName().trim().equalsIgnoreCase(other.getVariantName())) {
                        System.out.println("Another variant under this product already has that name!");
                        return false;
                    }
                }

                pv.setVariantName(variant.getVariantName().trim());
                pv.setPrice(variant.getPrice());
                return saveProductVariants(productVariants);
            }
        }

        //If product variant isn't found:
        System.out.println("Product variant not found: " + variant.getVariantId());
        return false;
    }

    //Delete by variant ID string
    public boolean deleteProductVariant(String variantId) {
        if (variantId == null || variantId.isBlank()) {
            System.out.println("Variant ID cannot be null or empty.");
            return false;
        }

        List<ProductVariant> productVariants = readProductVariants();
        Iterator<ProductVariant> iterator = productVariants.iterator();

        while (iterator.hasNext()) {
            ProductVariant pv = iterator.next();
            if (pv.getVariantId() != null && pv.getVariantId().equalsIgnoreCase(variantId.trim())) {
                iterator.remove(); //Deletes a specific variant
                return saveProductVariants(productVariants);
            }
        }

        System.out.println("Product variant not found: " + variantId);
        return false;
    }

    //Delete all variants belonging to a specific product (used when deleting a parent product)
    public boolean deleteProductVariantsByProductId(String productId) {
        if (productId == null || productId.isBlank()) {
            return false;
        }

        List<ProductVariant> productVariants = readProductVariants();
        boolean removedAny = false;
        Iterator<ProductVariant> iterator = productVariants.iterator();

        while (iterator.hasNext()) {
            ProductVariant pv = iterator.next();
            if (pv.getProductId() != null && pv.getProductId().equalsIgnoreCase(productId.trim())) {
                iterator.remove();
                removedAny = true;
            }
        }

        if (removedAny) {
            return saveProductVariants(productVariants);
        }
        return true;
    }
}
