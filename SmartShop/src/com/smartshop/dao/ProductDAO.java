package com.smartshop.dao;

import com.smartshop.entity.Product;
import com.smartshop.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // Requirement 2.1: View sorted list of products 
    public List<Product> getAllProductsSorted() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY product_name ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                products.add(new Product(rs.getInt("product_id"), rs.getString("product_name"),
                        rs.getString("description"), rs.getDouble("price"), rs.getInt("quantity")));
            }
        }
        System.out.println(products);
        return products;
    }

    // Requirement 2.4: Search Products by Name or Keyword 
    public List<Product> searchProducts(String keyword) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE product_name LIKE ? OR description LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                products.add(new Product(rs.getInt("product_id"), rs.getString("product_name"),
                        rs.getString("description"), rs.getDouble("price"), rs.getInt("quantity")));
            }
        }
        return products;
    }
    
    // Helper method for purchase
    public Product getProductById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Product(rs.getInt("product_id"), rs.getString("product_name"),
                        rs.getString("description"), rs.getDouble("price"), rs.getInt("quantity"));
            }
        }
        return null;
    }

    /**
     * Retrieves the price of a specific product from the database.
     * Used by PurchaseService to calculate the total bill (Epic 2.2 / 3.2).
     */
    public double getProductPrice(int productId) {
        String query = "SELECT price FROM products WHERE product_id = ?";
        double price = 0.0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            if (conn == null) return 0.0;

            pstmt.setInt(1, productId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    price = rs.getDouble("price");
                } else {
                    System.out.println("Warning: Product ID " + productId + " not found.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching product price: " + e.getMessage());
        }
        
        return price;
    }
    
    
    /**
     * User Story 2.2: Updates the stock quantity of a product after a purchase.
     * * @param productId The ID of the product to update.
     * @param newQuantity The new quantity to set (available - purchased).
     * @return true if the update was successful, false otherwise.
     */
    public boolean updateStock(int productId, int newQuantity) {
        // SQL query to update the quantity in the products table
        String query = "UPDATE products SET quantity = ? WHERE product_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            if (conn == null) {
                return false;
            }

            // Set the parameters for the prepared statement
            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, productId);

            // Execute the update
            int rowsUpdated = pstmt.executeUpdate();
            
            // Return true if at least one row was updated
            return rowsUpdated > 0;

        } catch (SQLException e) {
            System.err.println("Error updating product stock: " + e.getMessage());
            return false;
        }
    }
    
	
}