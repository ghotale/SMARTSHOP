package com.smartshop.dao;

import com.smartshop.entity.Purchase;
import com.smartshop.util.DBConnection;
import java.sql.*;

public class PurchaseDAO {

    // Requirement 2.2: Add Product to Cart (Save as Purchase)
    public boolean purchaseProduct(int userId, int productId, int quantity) throws SQLException {
        String insertPurchaseSQL = "INSERT INTO purchases (user_id, product_id, quantity) VALUES (?, ?, ?)";
        String updateStockSQL = "UPDATE products SET quantity = quantity - ? WHERE product_id = ? AND quantity >= ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Update stock
            try (PreparedStatement updateStmt = conn.prepareStatement(updateStockSQL)) {
                updateStmt.setInt(1, quantity);
                updateStmt.setInt(2, productId);
                updateStmt.setInt(3, quantity);
                int updatedRows = updateStmt.executeUpdate();
                if (updatedRows == 0) throw new SQLException("Insufficient stock");
            }

            // 2. Record purchase
            try (PreparedStatement insertStmt = conn.prepareStatement(insertPurchaseSQL)) {
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, productId);
                insertStmt.setInt(3, quantity);
                insertStmt.executeUpdate();
            }

            conn.commit(); // Commit transaction
            return true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }
    
    
    /**
     * User Story 2.2: Persists a purchase record into the database.
     * Maps the Purchase object to the 'purchases' table.
     */
    public boolean savePurchase(Purchase purchase) {
        // SQL matching the schema: user_id and product_id are Foreign Keys
        String query = "INSERT INTO purchases (user_id, product_id, quantity, total_amount) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            if (conn == null) return false;

            // Setting parameters from the Purchase entity object
            pstmt.setInt(1, purchase.getCustomerId());
            pstmt.setInt(2, purchase.getProductId());
            pstmt.setInt(3, purchase.getQuantity());
            pstmt.setDouble(4, purchase.getTotalAmount());

            // executeUpdate returns 1 if the record was inserted successfully
            int rowsAffected = pstmt.executeUpdate();
            
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error saving purchase record: " + e.getMessage());
            return false;
        }
    }
    
    
 // US 4.5: Retrieve orders for a specific user
    public void viewUserPurchaseHistory(int userId) {
        String query = "SELECT p.purchase_date, pr.product_name, p.quantity, p.total_amount " +
                       "FROM purchases p JOIN products pr ON p.product_id = pr.product_id " +
                       "WHERE p.user_id = ? ORDER BY p.purchase_date DESC"; 

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            System.out.println("Date | Product Name | Qty | Total");
            while (rs.next()) {
                System.out.printf("%s | %s | %d | %.2f\n", 
                    rs.getTimestamp("purchase_date"), rs.getString("product_name"),
                    rs.getInt("quantity"), rs.getDouble("total_amount"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching history: " + e.getMessage());
        }
    }
    
    /**
     * User Story 2.3: Fetch and display purchased items for the logged-in user.
     * Displays Name, Quantity, Price, and Subtotal.
     */
    public void getCartItemsByUserId(int userId) {
        // SQL query to fetch cart details [cite: 286]
        String query = "SELECT pr.product_name, p.quantity, pr.price, p.total_amount " +
                       "FROM purchases p " +
                       "JOIN products pr ON p.product_id = pr.product_id " +
                       "WHERE p.user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            if (conn == null) return;

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            System.out.println("\n--- Your Cart Items ---");
            System.out.println("Product Name | Quantity | Price | Subtotal");
            System.out.println("-------------------------------------------");

            double finalTotal = 0;
            boolean hasItems = false;

            while (rs.next()) {
                hasItems = true;
                String name = rs.getString("product_name");
                int qty = rs.getInt("quantity");
                double price = rs.getDouble("price");
                double subtotal = rs.getDouble("total_amount");
                finalTotal += subtotal;

                System.out.printf("%-13s | %-8d | %-5.2f | %-8.2f\n", 
                                  name, qty, price, subtotal);
            }

            if (!hasItems) {
                System.out.println("Your cart is empty.");
            } else {
                System.out.println("-------------------------------------------");
                System.out.printf("Total Amount >> %.2f\n", finalTotal); // 
            }

        } catch (SQLException e) {
            System.err.println("Error fetching cart: " + e.getMessage());
        }
    }
    
}