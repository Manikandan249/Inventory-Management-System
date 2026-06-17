package com.inventory.model;

/**
 * Product.java
 * --------------------------------------------------------------------
 * This is the MODEL (also called POJO / Entity) class.
 *
 * It represents a single row of the "products" table as a Java object.
 * Every field here maps directly to a column in the database:
 *
 *      productId      -> product_id
 *      productName    -> product_name
 *      category       -> category
 *      quantity       -> quantity
 *      price          -> price
 *      supplierName   -> supplier_name
 *
 * WHY THIS CLASS EXISTS (interview talking point):
 * Instead of passing around raw database values (ints, Strings, doubles)
 * separately through the application, we group them into one object.
 * This is the core idea of OOP: bundling related data together.
 *
 * ENCAPSULATION:
 * All fields are declared "private" so they cannot be accessed directly
 * from outside the class. Access is only possible through public
 * getter and setter methods. This protects the internal state of the
 * object and allows us to add validation later without breaking other code.
 * --------------------------------------------------------------------
 */
public class Product {

    private int productId;
    private String productName;
    private String category;
    private int quantity;
    private double price;
    private String supplierName;

    /**
     * No-argument constructor.
     * Required so frameworks/tools (and our own code) can create an
     * empty Product object and fill in values later using setters.
     */
    public Product() {
    }

    /**
     * Constructor used when CREATING a new product.
     * Notice there is no productId parameter here — that's because
     * MySQL's AUTO_INCREMENT will generate the ID automatically when
     * the row is inserted. We don't need to (and shouldn't) supply it.
     */
    public Product(String productName, String category, int quantity, double price, String supplierName) {
        this.productName = productName;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.supplierName = supplierName;
    }

    /**
     * Constructor used when READING a product back from the database.
     * Here we DO have the productId (it already exists in the table),
     * so it is included as a parameter.
     */
    public Product(int productId, String productName, String category, int quantity, double price, String supplierName) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.supplierName = supplierName;
    }

    // ---------------------------------------------------------------
    // Getters and Setters
    // (This is the standard Java Bean pattern that enables encapsulation)
    // ---------------------------------------------------------------

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    /**
     * Convenience business method: total value of this single product
     * in stock = quantity * price. Used by InventoryService when
     * calculating total inventory value, and kept here because it is
     * a calculation that belongs to the Product itself (its own data).
     */
    public double getTotalValue() {
        return quantity * price;
    }

    /**
     * toString() is overridden so that printing a Product object
     * (e.g., System.out.println(product)) gives a human-readable
     * result instead of something like "Product@1b6d3586".
     */
    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", category='" + category + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", supplierName='" + supplierName + '\'' +
                '}';
    }
}
