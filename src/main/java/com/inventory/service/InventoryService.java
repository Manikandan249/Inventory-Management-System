package com.inventory.service;

import com.inventory.dao.ProductDAO;
import com.inventory.model.Product;
import com.inventory.util.ProductNotFoundException;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

/**
 * InventoryService.java
 * --------------------------------------------------------------------
 * SERVICE LAYER - sits between Main (the UI) and ProductDAO (the database).
 *
 * WHY DO WE NEED THIS LAYER? (interview talking point)
 * Main.java should only worry about reading user input and displaying
 * results. ProductDAO should only worry about SQL. Business RULES
 * (validation, what counts as "low stock", how totals are calculated)
 * belong in their own layer so that:
 *   1. The same validation logic is reused everywhere it's needed.
 *   2. If business rules change later (e.g., low-stock threshold
 *      changes from 10 to 20), only this one class is touched.
 *   3. The DAO stays a "dumb" layer that just executes SQL, making it
 *      easy to unit test the business logic separately from the
 *      database.
 *
 * This class also demonstrates the Java Collections Framework (using
 * List<Product> and Comparator for in-memory sorting where useful) and
 * exception handling (validating input and throwing meaningful errors).
 * --------------------------------------------------------------------
 */
public class InventoryService {

    // Below this quantity, a product is considered "low stock"
    private static final int LOW_STOCK_THRESHOLD = 10;

    private final ProductDAO productDAO;

    /**
     * Constructor injection: the Service receives its ProductDAO
     * instance from outside rather than creating it itself with
     * "new ProductDAO()" inside every method. This is a lightweight
     * form of Dependency Injection, useful to mention in interviews.
     */
    public InventoryService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    /**
     * Validates input and adds a new product to the inventory.
     *
     * @throws IllegalArgumentException if input values are invalid
     * @throws SQLException if the database operation fails
     */
    public boolean addProduct(String name, String category, int quantity, double price, String supplier)
            throws SQLException {

        validateProductInput(name, category, quantity, price, supplier);

        Product product = new Product(name, category, quantity, price, supplier);
        return productDAO.addProduct(product);
    }

    /**
     * @return list of every product currently in the inventory
     */
    public List<Product> viewAllProducts() throws SQLException {
        return productDAO.getAllProducts();
    }

    /**
     * Looks up one product by ID.
     *
     * @throws ProductNotFoundException if no product exists with that ID
     */
    public Product searchProductById(int productId) throws SQLException, ProductNotFoundException {
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            throw new ProductNotFoundException("No product found with ID: " + productId);
        }
        return product;
    }

    /**
     * Updates an existing product. Confirms the product exists first,
     * so the user gets a clear "not found" message instead of a silent
     * no-op update.
     *
     * @throws ProductNotFoundException if no product exists with that ID
     */
    public boolean updateProduct(int productId, String name, String category, int quantity,
                                  double price, String supplier)
            throws SQLException, ProductNotFoundException {

        // Re-uses searchProductById to confirm existence (DRY principle)
        searchProductById(productId);

        validateProductInput(name, category, quantity, price, supplier);

        Product updatedProduct = new Product(productId, name, category, quantity, price, supplier);
        return productDAO.updateProduct(updatedProduct);
    }

    /**
     * Deletes a product after confirming it exists.
     *
     * @throws ProductNotFoundException if no product exists with that ID
     */
    public boolean deleteProduct(int productId) throws SQLException, ProductNotFoundException {
        searchProductById(productId);
        return productDAO.deleteProduct(productId);
    }

    /**
     * @return list of products with quantity below LOW_STOCK_THRESHOLD
     */
    public List<Product> getLowStockProducts() throws SQLException {
        return productDAO.getLowStockProducts(LOW_STOCK_THRESHOLD);
    }

    /**
     * Calculates the total monetary value of the entire inventory
     * (sum of quantity * price across all products).
     *
     * This demonstrates the Collections Framework: we fetch a List of
     * Products and iterate over it with a simple loop (could also be
     * written using Java Streams: products.stream()
     * .mapToDouble(Product::getTotalValue).sum() — both versions are
     * good to know for interviews).
     */
    public double calculateTotalInventoryValue() throws SQLException {
        List<Product> products = productDAO.getAllProducts();
        double total = 0.0;
        for (Product product : products) {
            total += product.getTotalValue();
        }
        return total;
    }

    /**
     * Returns all products sorted by price.
     *
     * For this method we fetch the unsorted list from the DAO and sort
     * it in Java memory using a Comparator, to demonstrate the
     * Collections Framework's sorting capability (as an alternative to
     * letting the database do it with ORDER BY, which ProductDAO also
     * supports via getProductsSortedByPrice()).
     *
     * @param ascending true = cheapest first, false = most expensive first
     */
    public List<Product> sortProductsByPrice(boolean ascending) throws SQLException {
        List<Product> products = productDAO.getAllProducts();

        Comparator<Product> byPrice = Comparator.comparingDouble(Product::getPrice);
        if (!ascending) {
            byPrice = byPrice.reversed();
        }
        products.sort(byPrice);

        return products;
    }

    /**
     * Centralized validation rules for product data, used by both
     * addProduct() and updateProduct() so the rules are defined once.
     *
     * @throws IllegalArgumentException with a descriptive message if any
     *         field is invalid
     */
    private void validateProductInput(String name, String category, int quantity, double price, String supplier) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        if (supplier == null || supplier.trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier name cannot be empty.");
        }
    }
}
