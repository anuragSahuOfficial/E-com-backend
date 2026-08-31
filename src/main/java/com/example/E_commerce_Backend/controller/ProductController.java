package com.example.E_commerce_Backend.controller;

import com.example.E_commerce_Backend.entities.Product;
import com.example.E_commerce_Backend.entities.User;
import com.example.E_commerce_Backend.services.ProductServices;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 This file is a Spring Boot REST controller — it handles HTTP requests that come to URLs like:
 http://localhost:8080/api/products
 and returns data (usually in JSON) to the frontend — for example, your React app at http://localhost:5173.
 */
@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}, allowCredentials = "true")
@RequestMapping("/api/products")

/*
    @RestController → tells Spring this class handles HTTP API requests and automatically returns JSON instead of HTML.
    @CrossOrigin(...) → allows your React frontend (running at localhost:5173) to call this backend (CORS = Cross-Origin Resource Sharing).
    @RequestMapping("/api/products") → means every endpoint inside this controller will start with /api/products.
*/

public class ProductController {

    @Autowired
    //This injects (@Autowired) your ProductServices class — that service probably contains logic to fetch products from the database.
    private ProductServices productService;

    @GetMapping
    //This method will handle a GET request to /api/products.
    public ResponseEntity<Map<String, Object>> getProducts(

            /**

             This defines the method that will handle the request.
             ResponseEntity<Map<String, Object>> → means it returns a response (status + data map).
             @RequestParam(required = false) → means category comes from the URL (like ?category=phones), and it’s optional.
             HttpServletRequest request → gives you access to details of the incoming request (like user info added by a filter).

             **/

            @RequestParam(required = false) String category,
            HttpServletRequest request) {

        try {
            //Step 1: Check Authentication
            User authenticatedUser = (User) request.getAttribute("authenticatedUser");
            if (authenticatedUser == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
            }

            //Step 2: Fetch Products
            List<Product> products = productService.getProductsByCategory(category);
            //This calls your service to get products filtered by category.
            //If category is null, it might just return all products.

            //Step 3: Build a Response Map
            //They are building a JSON-like structure manually using Java Map and List.
            //✅ Creates an empty map for your full JSON response.
            //You will later put user info + product info into it.
            Map<String, Object> response = new HashMap<>();

            // Add user info
            // ✅ Creates another small map just for the user’s details.
            Map<String, String> userInfo = new HashMap<>();
            userInfo.put("name", authenticatedUser.getUsername());
            userInfo.put("role", authenticatedUser.getRole().name());
            response.put("user", userInfo);

            // Add product details
            /**
             Goes through each Product in the list.
             Extracts its info (id, name, description, etc.)
             Fetches its images (from the service)
             Adds all this to a list of products (productList)
             **/

            // ✅ Creates an empty list to store all products’ details.
            List<Map<String, Object>> productList = new ArrayList<>();

            // ✅ Loops through every product fetched from the database.
            for (Product product : products) {
                Map<String, Object> productDetails = new HashMap<>();
                // For each product, make a new map to store its details (like name, price, etc.).
                productDetails.put("product_id", product.getProductId());
                productDetails.put("name", product.getName());
                productDetails.put("description", product.getDescription());
                productDetails.put("price", product.getPrice());
                productDetails.put("stock", product.getStock());

                // Fetch product images
                List<String> images = productService.getProductImages(product.getProductId());
                productDetails.put("images", images);
                productList.add(productDetails);
                // ✅ Adds the completed product map into the big product list.
            }

            response.put("products", productList);
            return ResponseEntity.ok(response);
            //Finally, attach the products list to the response and send HTTP 200 OK.

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
            //If something goes wrong, it catches the exception and returns a 400 Bad Request with an error message.
        }
    }
}
