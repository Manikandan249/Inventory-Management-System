package com.inventory.main;

import com.inventory.dao.ProductDAO;
import com.inventory.model.Product;
import com.inventory.service.InventoryService;
import com.inventory.util.ProductNotFoundException;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Main.java
 * --------------------------------------------------------------------
 * ENTRY POINT of the application - this is the only class with a
 * main() method, and it acts purely as the PRESENTATION / UI layer.
 *
 * RESPONSIBILITIES OF THIS CLASS:
 *   - Display the menu
 *   - Read user input (Scanner)
 *   - Call the appropriate InventoryService method
 *   - Print the result / catch and display errors
 *
 * This class deliberately contains NO SQL and NO business validation
 * rules - those live in ProductDAO and InventoryService respectively.
 * That separation is the main architectural point to highlight when
 * explaining this project in an interview.
 * --------------------------------------------------------------------
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final InventoryService inventoryService = new InventoryService(new ProductDAO());

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println(" INVENTORY MANAGEMENT SYSTEM");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> handleAddProduct();
                    case 2 -> handleViewAllProducts();
                    case 3 -> handleSearchProductById();
                    case 4 -> handleUpdateProduct();
                    case 5 -> handleDeleteProduct();
                    case 6 -> handleLowStockAlert();
                    case 7 -> handleCalculateTotalInventoryValue();
                    case 8 -> handleSortProductsByPrice();
                    case 9 -> {
                        running = false;
                        System.out.println("Exiting Inventory Management System. Goodbye!");
                    }
                    default -> System.out.println("Invalid choice. Please enter a number between 1 and 9.");
                }
            } catch (SQLException e) {
                // Catches database-related failures (connection issues, bad SQL, etc.)
                System.out.println("Database error: " + e.getMessage());
            } catch (ProductNotFoundException e) {
                // Catches our custom business exception
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                // Catches validation failures from InventoryService
                System.out.println("Invalid input: " + e.getMessage());
            }

            System.out.println(); // blank line for readability between operations
        }

        scanner.close();
    }

    /** Prints the main menu options. */
    private static void printMenu() {
        System.out.println("-----------------------------------------");
        System.out.println("1. Add Product");
        System.out.println("2. View All Products");
        System.out.println("3. Search Product by ID");
        System.out.println("4. Update Product Information");
        System.out.println("5. Delete Product");
        System.out.println("6. Low Stock Alert (Quantity < 10)");
        System.out.println("7. Calculate Total Inventory Value");
        System.out.println("8. Sort Products by Price");
        System.out.println("9. Exit Application");
        System.out.println("-----------------------------------------");
    }

    // ---------------------------------------------------------------
    // Menu option handlers - one method per menu item, each one reads
    // the input it needs, calls InventoryService, then prints the result.
    // ---------------------------------------------------------------

    private static void handleAddProduct() throws SQLException {
        System.out.println("--- Add New Product ---");
        String name = readString("Product Name: ");
        String category = readString("Category: ");
        int quantity = readInt("Quantity: ");
        double price = readDouble("Price: ");
        String supplier = readString("Supplier Name: ");

        boolean added = inventoryService.addProduct(name, category, quantity, price, supplier);
        System.out.println(added ? "Product added successfully." : "Failed to add product.");
    }

    private static void handleViewAllProducts() throws SQLException {
        System.out.println("--- All Products ---");
        List<Product> products = inventoryService.viewAllProducts();
        printProductTable(products);
    }

    private static void handleSearchProductById() throws SQLException, ProductNotFoundException {
        int id = readInt("Enter Product ID to search: ");
        Product product = inventoryService.searchProductById(id);
        System.out.println("--- Product Found ---");
        printProductTable(List.of(product));
    }

    private static void handleUpdateProduct() throws SQLException, ProductNotFoundException {
        int id = readInt("Enter Product ID to update: ");

        // Show current data first so the user knows what they're changing
        Product existing = inventoryService.searchProductById(id);
        System.out.println("Current details:");
        printProductTable(List.of(existing));

        System.out.println("Enter new details below:");
        String name = readString("Product Name: ");
        String category = readString("Category: ");
        int quantity = readInt("Quantity: ");
        double price = readDouble("Price: ");
        String supplier = readString("Supplier Name: ");

        boolean updated = inventoryService.updateProduct(id, name, category, quantity, price, supplier);
        System.out.println(updated ? "Product updated successfully." : "Failed to update product.");
    }

    private static void handleDeleteProduct() throws SQLException, ProductNotFoundException {
        int id = readInt("Enter Product ID to delete: ");
        boolean deleted = inventoryService.deleteProduct(id);
        System.out.println(deleted ? "Product deleted successfully." : "Failed to delete product.");
    }

    private static void handleLowStockAlert() throws SQLException {
        System.out.println("--- Low Stock Products (Quantity < 10) ---");
        List<Product> lowStock = inventoryService.getLowStockProducts();
        if (lowStock.isEmpty()) {
            System.out.println("No products are currently low on stock.");
        } else {
            printProductTable(lowStock);
        }
    }

    private static void handleCalculateTotalInventoryValue() throws SQLException {
        double total = inventoryService.calculateTotalInventoryValue();
        System.out.printf("Total Inventory Value: %.2f%n", total);
    }

    private static void handleSortProductsByPrice() throws SQLException {
        String order = readString("Sort order - type ASC for low-to-high or DESC for high-to-low: ");
        boolean ascending = order.trim().equalsIgnoreCase("ASC");

        List<Product> sorted = inventoryService.sortProductsByPrice(ascending);
        System.out.println("--- Products Sorted by Price (" + (ascending ? "Ascending" : "Descending") + ") ---");
        printProductTable(sorted);
    }

    // ---------------------------------------------------------------
    // Input helper methods - keep Scanner-handling logic in one place
    // and re-prompt automatically if the user types something invalid.
    // ---------------------------------------------------------------

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            try {
                return Double.parseDouble(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    /**
     * Prints a list of products as a simple formatted table in the console.
     */
    private static void printProductTable(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products to display.");
            return;
        }

        System.out.printf("%-5s %-20s %-15s %-10s %-10s %-20s%n",
                "ID", "Name", "Category", "Quantity", "Price", "Supplier");
        System.out.println("---------------------------------------------------------------------------");

        for (Product p : products) {
            System.out.printf("%-5d %-20s %-15s %-10d %-10.2f %-20s%n",
                    p.getProductId(), p.getProductName(), p.getCategory(),
                    p.getQuantity(), p.getPrice(), p.getSupplierName());
        }
    }
}
