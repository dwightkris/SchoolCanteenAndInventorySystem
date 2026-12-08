package edu.schoolcanteensystem.services;

import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.models.ProductVariant;
import edu.schoolcanteensystem.storage.ProductRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//The customer's cart. All the rules live here, so the screen only has to show things.
public class CartService {

    //One line of the cart. The variant is null when the regular product is chosen.
    public record CartLine(Product product, ProductVariant variant, int quantity) {

        //A variant has its own full price. Without a variant, the product's regular price is used.
        public double unitPrice() {
            return variant != null ? variant.getPrice() : product.getPrice();
        }

        public double subtotal() {
            return unitPrice() * quantity;
        }

        public String displayName() {
            return variant != null ? product.getProductName() + " (" + variant.getVariantName() + ")" : product.getProductName();
        }
    }

    private final ProductRepository productRepository;
    private final List<CartLine> lines = new ArrayList<>();

    public CartService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    //Adds an item. Returns null if it worked, or a message that says why it did not.
    public String addItem(Product product, ProductVariant variant, int quantity) {
        if (product == null) {
            return "Product not found.";
        }

        //Always use the newest data from product.csv
        Product current = productRepository.findProductById(product.getProductId());

        if (current == null) {
            return "Sorry, " + product.getProductName() + " is no longer available.";
        }
        if (quantity <= 0) {
            return "The quantity must be at least 1.";
        }
        if (variant != null && !variant.getProductId().equalsIgnoreCase(current.getProductId())) {
            return "That option does not belong to " + current.getProductName() + ".";
        }

        int available = getAvailable(current);

        if (available <= 0) {
            return "Sorry, " + current.getProductName() + " is sold out.";
        }
        if (quantity > available) {
            return "Sorry, only " + available + " of " + current.getProductName() + " left.";
        }

        //If the same item (and option) is already in the cart, just increase its quantity
        for (int i = 0; i < lines.size(); i++) {
            CartLine line = lines.get(i);

            if (sameItem(line, current, variant)) {
                lines.set(i, new CartLine(current, variant, line.quantity() + quantity));
                return null;
            }
        }
        lines.add(new CartLine(current, variant, quantity));
        return null;
    }

    //Removes a line (line numbers start at 1). Returns false if there is no such line.
    public boolean removeLine(int lineNumber) {
        if (lineNumber < 1 || lineNumber > lines.size()) {
            return false;
        }
        lines.remove(lineNumber - 1);
        return true;
    }

    public void clear() {
        lines.clear();
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public List<CartLine> getLines() {
        return Collections.unmodifiableList(new ArrayList<>(lines));
    }

    //How many pieces are in the cart
    public int getItemCount() {
        int count = 0;

        for (CartLine line : lines) {
            count += line.quantity();
        }
        return count;
    }

    public double getTotal() {
        double total = 0;

        for (CartLine line : lines) {
            total += line.subtotal();
        }
        return Math.round(total * 100.0) / 100.0;
    }

    //How many of a product are already in the cart (all its options together)
    public int getQuantityInCart(String productId) {
        int total = 0;

        for (CartLine line : lines) {
            if (line.product().getProductId().equalsIgnoreCase(productId)) {
                total += line.quantity();
            }
        }
        return total;
    }

    //Stock that is still free to add to the cart
    public int getAvailable(Product product) {
        return product.getStockQuantity() - getQuantityInCart(product.getProductId());
    }

    private boolean sameItem(CartLine line, Product product, ProductVariant variant) {
        if (!line.product().getProductId().equalsIgnoreCase(product.getProductId())) {
            return false;
        }
        if (line.variant() == null || variant == null) {
            return line.variant() == null && variant == null;
        }
        return line.variant().getVariantId().equalsIgnoreCase(variant.getVariantId());
    }
}
