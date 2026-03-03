package com.smartshop.service;


public interface IProductService {

	void viewAllProducts();

	void searchProduct(String keyword);

	void checkStock(int readInt);


}
