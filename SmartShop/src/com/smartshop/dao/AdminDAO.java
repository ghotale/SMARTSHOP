package com.smartshop.dao;

import java.sql.*;
import com.smartshop.entity.Product;
import com.smartshop.util.DBConnection;

public class AdminDAO {
    /**
     * User Story 3.1: Add New Product
     * Returns true if successfully added, false otherwise.
     */
    public boolean addProduct(Product product) {
        String query = "INSERT INTO products (product_id, product_name, description, price, quantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, product.getProductId());
            ps.setString(2, product.getName());
            ps.setString(3, product.getDescription());
            ps.setDouble(4, product.getPrice());
            ps.setInt(5, product.getQuantity());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error adding product: " + e.getMessage());
            return false;
        }
    }

    /**
     * User Story 3.2: View Product Stock
     */
    public int getProductStock(int productId) throws SQLException {
        String query = "SELECT quantity FROM products WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("quantity");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching stock for ID " + productId + ": " + e.getMessage());
        }
        return -1; // Indicates product not found or error
    }


    /**
     * User Story 3.3: View Registered Users excluding passwords
     */
    public void displayAllUsers() {
        String query = "SELECT user_id, first_name, last_name, city, email, mobile FROM users";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("\n--- Registered Users ---");
            System.out.printf("%-10s | %-20s | %-15s | %-25s | %-15s\n", "ID", "Name", "City", "Email", "Mobile");
            System.out.println("---------------------------------------------------------------------------------------");

            while (rs.next()) {
                String fullName = rs.getString(2) + " " + rs.getString(3);
                System.out.printf("%-10d | %-20s | %-15s | %-25s | %-15s\n",
                        rs.getInt(1), fullName, rs.getString(4), rs.getString(5), rs.getString(6));
            }
        } catch (SQLException e) {
            System.err.println("Error displaying users: " + e.getMessage());
        }
    }

    /**
     * User Story 3.5: Update Product
     * Note: Dynamic column names in 'field' can be risky; ensure input is validated before calling.
     */
    public boolean updateProduct(int id, String field, Object value) {
        String query = "UPDATE products SET " + field + " = ? WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setObject(1, value);
            ps.setInt(2, id);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating product field '" + field + "': " + e.getMessage());
            return false;
        }
    }

    /**
     * User Story 3.6: Delete Product
     */
    public boolean deleteProduct(int productId) {
        String query = "DELETE FROM products WHERE product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, productId);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
            return false;
        }
    }
}