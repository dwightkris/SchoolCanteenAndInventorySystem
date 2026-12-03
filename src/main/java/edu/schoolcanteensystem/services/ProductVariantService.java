package edu.schoolcanteensystem.services;

import edu.schoolcanteensystem.models.ProductVariant;
import edu.schoolcanteensystem.storage.ProductVariantRepository;

import java.util.ArrayList;
import java.util.List;

public class ProductVariantService {

    private final ProductVariantRepository productVariantRepository;

    public ProductVariantService(ProductVariantRepository productVariantRepository) {
        this.productVariantRepository = productVariantRepository;
    }

    public boolean addProductVariant(ProductVariant productVariant) { //Add variant
        return productVariantRepository.addProductVariant(productVariant);
    }

    public List<ProductVariant> getAllVariants() { //Returns all variants
        return productVariantRepository.readProductVariants();
    }

    public ProductVariant getVariantById(String variantId) { //Gets variant by variant ID
        return productVariantRepository.findProductVariantByVariantId(variantId);
    }

    public List<ProductVariant> getVariantByProductId(String productId) { //get all variants by product ID
        return productVariantRepository.findProductVariantsByProductId(productId);
    }

    public boolean deleteVariant(String variantId) { //deletes variants
        return productVariantRepository.deleteProductVariant(variantId);
    }

    public boolean updateVariant(ProductVariant variant) { //updates variants
        return productVariantRepository.updateProductVariant(variant);
    }

    //Allows users to search partially by variant name
    public List<ProductVariant> searchVariants(String keyword) {
        List<ProductVariant> results = new ArrayList<>();

        if (keyword == null || keyword.isBlank()) {
            return results;
        }

        String searchKeyword = keyword.trim().toLowerCase();

        for (ProductVariant variant : productVariantRepository.readProductVariants()) {
            if (variant.getVariantName() != null && variant.getVariantName().toLowerCase().contains(searchKeyword)) {
                results.add(variant);
            }
        }
        return results;
    }
}
