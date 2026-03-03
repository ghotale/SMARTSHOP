package com.smartshop.main;

import com.smartshop.dao.AdminDAO;
import com.smartshop.dao.PurchaseDAO;
import com.smartshop.entity.Product;
import com.smartshop.entity.User;
import com.smartshop.service.*;
import com.smartshop.util.InputValidator;

import java.sql.SQLException;
import java.util.Scanner;

public class SmartShopApp {
    private static IUserService userService = new UserServiceImpl();
    private static IProductService productService = new ProductServiceImpl();
    private static IPurchaseService purchaseService = new PurchaseServiceImpl();
    private static AdminDAO adminDAO = new AdminDAO();
    private static PurchaseDAO purchaseDAO = new PurchaseDAO();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws SQLException {
        System.out.println("Welcome to E-Commerce Console Application");

        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Guest User (Browse Only)");
            System.out.println("2. User Registration");
            System.out.println("3. User Login");
            System.out.println("4. Admin Login");
            System.out.println("5. Exit");

            int choice = InputValidator.readInt("Enter your choice >> ");
            switch (choice) {
                case 1: showGuestMenu(); break;
                case 2: handleRegistration(); break;
                case 3: handleUserLogin(); break;
                case 4: handleAdminLogin(); break;
                case 5:
                    System.out.println("Thank you for using Smart Shop!");
                    System.exit(0);
                default:
                    System.out.println("Invalid Menu Option. Try again >> ");
            }
        }
    }

    // EPIC 2: Guest Operations (View Only)
    private static void showGuestMenu() {
        System.out.println("\nYou are browsing as a guest.");
        productService.viewAllProducts(); // Sorted list
        System.out.println("Note: Guests are not allowed to make purchases.");
    }

    // EPIC 1: User Registration
    private static void handleRegistration() {
        System.out.println("\n--- User Registration ---");
        User user = new User();
        System.out.print("Enter First Name >> "); user.setFirstName(scanner.nextLine());
        System.out.print("Enter Last Name >> "); user.setLastName(scanner.nextLine());
        System.out.print("Enter Username >> "); user.setUsername(scanner.nextLine());
        System.out.print("Enter Password >> "); user.setPassword(scanner.nextLine());
        System.out.print("Enter City >> "); user.setCity(scanner.nextLine());

        // US 4.1: Input Validation
        String email;
        do {
            System.out.print("Enter Email ID >> ");
            email = scanner.nextLine();

            // Check if the input is null, empty, or fails the validation logic
            if (email == null || email.trim().isEmpty() || !InputValidator.isValidEmail(email)) {
                System.out.println("Invalid Email ID! Please enter a valid email address (e.g., name@example.com).");
            }

        } while (email == null || email.trim().isEmpty() || !InputValidator.isValidEmail(email));

        user.setEmail(email.trim()); // trim() ensures no accidental leading/trailing spaces are saved

        String mobile;
        do {
            System.out.print("Enter Mobile Number >> ");
            mobile = scanner.nextLine();

            // Check for null OR invalid format
            if (mobile == null || !InputValidator.isValidMobile(mobile)) {
                System.out.println("Invalid mobile number! Please enter a valid 10-digit number.");
            }

        } while (mobile == null || !InputValidator.isValidMobile(mobile));

        user.setMobile(mobile);

        boolean check = userService.registerUser(user);
        if(check){
            System.out.println("Registration successful!");
        }

    }

    // EPIC 1 & 2: User Operations
    private static void handleUserLogin() {
        System.out.print("Enter Username >> "); String user = scanner.nextLine();
        System.out.print("Enter Password >> "); String pass = scanner.nextLine();

        User loggedInUser = userService.loginUser(user, pass);
        if (loggedInUser != null) {
            userSubMenu(loggedInUser);
        }
    }

    private static void userSubMenu(User user) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- USER OPERATIONS ---");
            System.out.println("1. View Products\n2. Search Product\n3. Add to Cart\n4. View Cart\n5. View Purchase History\n6. Logout");
            int choice = InputValidator.readInt("Choice >> ");

            switch (choice) {
                case 1: productService.viewAllProducts(); break;
                case 2:
                    System.out.print("Enter keyword >> ");
                    productService.searchProduct(scanner.nextLine()); break;
                case 3:
                    int pId = InputValidator.readInt("Product ID >> ");
                    int qty = InputValidator.readInt("Quantity >> ");
                    purchaseService.buyProduct(user.getUserId(), pId, qty); break;
                case 4: purchaseService.viewCart(user.getUserId()); break;
                case 5: purchaseService.viewHistory(user.getUserId()); break;
                case 6: back = true; break;
            }
        }
    }

    // EPIC 3: Admin Operations
    private static void handleAdminLogin() throws SQLException {
        System.out.print("Admin Username >> ");
        String adminInput = scanner.nextLine();
        System.out.print("Admin Password >> ");
        String passInput = scanner.nextLine();

        // Call the service layer
        User loggedInAdmin = userService.loginAdmin(adminInput, passInput);

        if (loggedInAdmin != null) {
            // Pass the admin object to the next method as you requested
            adminSubMenu(loggedInAdmin);
        }
    }
    private static void adminSubMenu(User admin) throws SQLException {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- ADMIN OPERATIONS (Logged in: " + admin.getFirstName() + ") ---");
            System.out.println("1. Add Product");
            System.out.println("2. Update Product"); // Uses your dynamic method
            System.out.println("3. Delete Product");
            System.out.println("4. View Stock");
            System.out.println("5. View Registered Users");
            System.out.println("6. User Purchase History");
            System.out.println("7. Logout");

            int choice = InputValidator.readInt("Choice >> ");

            switch (choice) {
                case 1:
                    // Existing Add Product Logic
                    System.out.println("Enter the new product details to be added:");
                    System.out.print("Enter Product Name >> "); String name = scanner.nextLine();
                    System.out.print("Enter Description >> "); String desc = scanner.nextLine();
                    System.out.print("Enter Product Price >> "); double price = scanner.nextDouble();
                    System.out.print("Enter Product Quantity >> "); int qty = scanner.nextInt();
                    scanner.nextLine();

                    Product p = new Product();
                    p.setName(name); p.setDescription(desc); p.setPrice(price); p.setQuantity(qty);

                    if (adminDAO.addProduct(p)) System.out.println("Product added successfully!");
                    else System.out.println("Something went wrong.");
                    break;

                case 2:
                    // Dynamic Update Logic using your DAO method
                    System.out.print("Enter Product ID to Update >> ");
                    int upId = scanner.nextInt();
                    scanner.nextLine(); // Clear buffer

                    System.out.println("What would you like to update?");
                    System.out.println("a. Name | b. Description | c. Price | d. Quantity");
                    System.out.print("Selection >> ");
                    String subChoice = scanner.nextLine().toLowerCase();

                    boolean success = false;
                    switch (subChoice) {
                        case "a":
                            System.out.print("Enter New Name >> ");
                            success = adminDAO.updateProduct(upId, "name", scanner.nextLine());
                            break;
                        case "b":
                            System.out.print("Enter New Description >> ");
                            success = adminDAO.updateProduct(upId, "description", scanner.nextLine());
                            break;
                        case "c":
                            System.out.print("Enter New Price >> ");
                            success = adminDAO.updateProduct(upId, "price", scanner.nextDouble());
                            scanner.nextLine();
                            break;
                        case "d":
                            System.out.print("Enter New Quantity >> ");
                            success = adminDAO.updateProduct(upId, "quantity", scanner.nextInt());
                            scanner.nextLine();
                            break;
                        default:
                            System.out.println("Invalid selection.");
                            continue;
                    }

                    if (success) System.out.println("[Success] Product updated!");
                    else System.out.println("[Error] Update failed. Check ID.");
                    break;

                case 3:
                    System.out.print("Enter Product ID to Delete >> ");
                    int delId = scanner.nextInt();
                    scanner.nextLine();
                    if (adminDAO.deleteProduct(delId)) System.out.println("[Success] Product deleted.");
                    else System.out.println("[Error] Delete failed.");
                    break;

                case 4:
                    productService.checkStock(InputValidator.readInt("Product ID >> "));
                    break;

                case 5:
                    adminDAO.displayAllUsers();
                    break;

                case 6:
                    System.out.print("Enter user ID >> ");
                    purchaseDAO.viewUserPurchaseHistory(scanner.nextInt());
                    scanner.nextLine();
                    break;

                case 7:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}