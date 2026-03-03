package com.smartshop.service;

import com.smartshop.dao.ProductDAO;
import com.smartshop.entity.Product;
import com.smartshop.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ProductServiceImpl implements IProductService{
    public ProductDAO productDAO = new ProductDAO();
    @Override
    public void viewAllProducts() {

        List<Product> products = null;
        try {
            // 1. Fetch the data from the DAO
            products = productDAO.getAllProductsSorted();

            // 2. Check if the list is empty
            if (products.isEmpty()) {
                System.out.println("No products found in the database.");
            } else {
                // 3. Print the products to the console
                System.out.println("--- Sorted Product List ---");
                for (Product p : products) {
                    System.out.println(p);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error viewing products: " + e.getMessage());
            // e.printStackTrace(); // Optional: Keep for deep debugging
        }
    }

    @Override
    public void searchProduct(String keyword) {
        // US 2.4: Case-insensitive search
        List<Product> results = null;
        try {
            results = productDAO.searchProducts(keyword);
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        if (results.isEmpty()) {
            System.out.println("No products found matching: " + keyword);
        } else {
            results.forEach(System.out::println);
        }

    }

    @Override
    public void checkStock(int productId) {
        // 2. The SQL Query
        String query = "SELECT quantity, product_name FROM products WHERE product_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, productId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int currentStock = rs.getInt("quantity");
                    String product_name = rs.getString(2);

                    if (currentStock > 0) {
                        System.out.println("Item in stock." + " Product: "  + product_name + " - Current quantity: " + currentStock);
                    } else {
                        System.out.println("Out of stock!");
                    }
                } else {
                    System.out.println("Product ID " + productId + " not found.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }

    }
}
