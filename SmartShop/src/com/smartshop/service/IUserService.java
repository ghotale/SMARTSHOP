package com.smartshop.service;

import com.smartshop.entity.User;

public interface IUserService {

	boolean registerUser(User user);

	User loginUser(String username, String password);

	User loginAdmin(String username, String password);


}
