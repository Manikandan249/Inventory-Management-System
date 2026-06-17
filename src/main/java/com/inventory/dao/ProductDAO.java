package com.inventory.dao;

import com.inventory.model.Product;
import com.inventory.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * ProductDAO.java
 * --------------------------------------------------------------------
 * DAO = Data Access Object.
 *
 * This is the ONLY class in the entire project that talks directly to
 * the database. Every SQL statement lives here, and nowhere else.
 *
 * WHY THIS MATTERS (interview talking point - "Separation of Concerns"):
 * If tomorrow we switched from MySQL to PostgreSQL, or from JDBC to
 * Hibernate, only this class would need to change. The Service layer
 * and the Main class would not need to know or care, because they only
 * ever talk to ProductDAO through its method signatures (addProduct,
 * getAllProducts, etc.), never through raw SQL.
 *
 * JDBC PATTERN USED IN EVERY METHOD:
 *   1. Get a Connection (try-with-resources auto-closes it).
 *   2. Create a PreparedStatement with placeholders (?).
 *   3. Set parameter values using setXxx() methods - this PREVENTS SQL
 *      INJECTION, unlike string-concatenated queries.
 *   4. Execute the statement.
 *   5. Process the ResultSet (for SELECT queries).
 * --------------------------------------------------------------------
 */
public class ProductDAO {

    /**
     * Inserts a new product row into the products table.
     * The product_id column is AUTO_INCREMENT, so we never insert it
     * ourselves - MySQL generates it.
     *
     * @param product the Product to insert (productId is ignored)
     * @return true if exactly one row was inserted
     * @throws SQLException if the insert fails (e.g., DB connection lost)
     */
    public boolean addProduct(Product product) throws SQLException {
        String sql = "INSERT INTO products (product_name, category, quantity, price, supplier_name) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getProductName());
            stmt.setString(2, product.getCategory());
            stmt.setInt(3, product.getQuantity());
            stmt.setDouble(4, product.getPrice());
            stmt.setString(5, product.getSupplierName());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Retrieves every product in the table.
     *
     * @return a List of Product objects (empty list if table has no rows)
     * @throws SQLException if the query fails
     */
    public List<Product> getAllProducts() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY product_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Finds a single product by its primary key.
     *
     * @param productId the ID to search for
     * @return the matching Product, or null if no row has that ID
     * @throws SQLException if the query fails
     */
    public Product getProductById(int productId) throws SQLException {
        String sql = "SELECT * FROM products WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToProduct(rs);
                }
            }
        }
        return null; // no product found with this ID
    }

    /**
     * Updates all editable fields of an existing product.
     * The productId of the passed-in Product tells us WHICH row to update.
     *
     * @param product a Product object containing the new values and the
     *                 existing productId
     * @return true if a row was actually updated (false if no row matched
     *         that productId)
     * @throws SQLException if the update fails
     */
    public boolean updateProduct(Product product) throws SQLException {
        String sql = "UPDATE products SET product_name = ?, category = ?, quantity = ?, " +
                     "price = ?, supplier_name = ? WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getProductName());
            stmt.setString(2, product.getCategory());
            stmt.setInt(3, product.getQuantity());
            stmt.setDouble(4, product.getPrice());
            stmt.setString(5, product.getSupplierName());
            stmt.setInt(6, product.getProductId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Deletes a product row by its primary key.
     *
     * @param productId the ID of the product to delete
     * @return true if a row was deleted, false if no row had that ID
     * @throws SQLException if the delete fails
     */
    public boolean deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * Returns every product whose quantity is below the given threshold.
     * Used for the "Low Stock Alert" feature (threshold = 10 by default).
     *
     * @param threshold the quantity below which a product is "low stock"
     * @return list of low-stock products
     * @throws SQLException if the query fails
     */
    public List<Product> getLowStockProducts(int threshold) throws SQLException {
        List<Product> lowStockProducts = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE quantity < ? ORDER BY quantity ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, threshold);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lowStockProducts.add(mapRowToProduct(rs));
                }
            }
        }
        return lowStockProducts;
    }

    /**
     * Returns all products sorted by price, using the database's own
     * ORDER BY clause (more efficient than fetching everything and
     * sorting in Java, and a good JDBC talking point in interviews).
     *
     * @param ascending true for low-to-high, false for high-to-low
     * @return sorted list of products
     * @throws SQLException if the query fails
     */
    public List<Product> getProductsSortedByPrice(boolean ascending) throws SQLException {
        List<Product> products = new ArrayList<>();
        String direction = ascending ? "ASC" : "DESC";
        String sql = "SELECT * FROM products ORDER BY price " + direction;
        // Note: 'direction' is a fixed internal value ("ASC"/"DESC"), never
        // user input, so it is safe to place directly in the SQL string here.

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                products.add(mapRowToProduct(rs));
            }
        }
        return products;
    }

    /**
     * Helper method that converts the CURRENT ROW of a ResultSet into a
     * Product object. Extracted into its own method to avoid repeating
     * this mapping code in every query method above (DRY principle).
     *
     * @param rs a ResultSet positioned at a valid row (after rs.next())
     * @return a fully populated Product object
     * @throws SQLException if a column cannot be read
     */
    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("product_id"),
                rs.getString("product_name"),
                rs.getString("category"),
                rs.getInt("quantity"),
                rs.getDouble("price"),
                rs.getString("supplier_name")
        );
    }
}
