package com.smartshop.service;

public interface IPurchaseService {

	void buyProduct(int userId, int productId, int quantity);

	void viewHistory(int userId);

	void viewCart(int userId);

}
