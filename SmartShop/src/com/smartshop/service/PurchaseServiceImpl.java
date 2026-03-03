package com.smartshop.service;

import com.smartshop.dao.AdminDAO;
import com.smartshop.dao.ProductDAO;
import com.smartshop.dao.PurchaseDAO;
import com.smartshop.entity.Purchase;

import java.sql.SQLException;

public class PurchaseServiceImpl implements IPurchaseService{

    private PurchaseDAO purchaseDAO = new PurchaseDAO();
    private ProductDAO productDAO = new ProductDAO();
    private AdminDAO adminDAO = new AdminDAO();


    @Override
    public void buyProduct(int userId, int productId, int quantity) {
        // Step 1: Check Stock Availability (US 2.2)
        int availableStock = 0;
        try {
            availableStock = adminDAO.getProductStock(productId);
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        if (availableStock < quantity) {
            System.out.println("Error: Insufficient stock. Available: " + availableStock);
            return;
        }

        // Step 2: Calculate total amount
        double price = productDAO.getProductPrice(productId);
        double total = price * quantity;

        // Step 3: Record Purchase (US 2.2)
        Purchase purchase = new Purchase(userId, productId, quantity, total);
        boolean success = purchaseDAO.savePurchase(purchase);

        if (success) {
            // Step 4: Update Inventory immediately (US 2.2)
            productDAO.updateStock(productId, availableStock - quantity);
            System.out.println("Purchase successful! Total Bill: " + total);
        } else {
            System.out.println("Transaction failed. Please try again.");
        }
    }

    @Override
    public void viewHistory(int userId) {
        // US 4.5: View all past orders for a specific user
        purchaseDAO.viewUserPurchaseHistory(userId);
    }

    @Override
    public void viewCart(int userId) {
        // Business Logic: Fetch and display items
        System.out.println("Fetching your cart/purchased items..."); // [cite: 286]
        purchaseDAO.getCartItemsByUserId(userId);

    }
}
