package com.example.E_commerce_Backend.services;


import com.example.E_commerce_Backend.entities.OrderItem;
import com.example.E_commerce_Backend.entities.Product;
import com.example.E_commerce_Backend.entities.ProductImage;
import com.example.E_commerce_Backend.entities.User;
import com.example.E_commerce_Backend.repository.OrderItemRepository;
import com.example.E_commerce_Backend.repository.ProductImageRepository;
import com.example.E_commerce_Backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderServices {

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    /**
     * Fetches all successful orders for a given user and returns the required response format.
     *
     * @param user The authenticated user object.
     * @return A map containing the user's role, username, and ordered products.
     */
    public Map<String, Object> getOrdersForUser(User user) {

        /*This method takes the currently authenticated user and returns all their successful orders in a custom structured JSON format*/


        // Fetch all successful order items for the user
        /*It calls a custom repository method (findSuccessfulOrderItemsByUserId)
        This method retrieves all OrderItem entries where the user ID matches and the order status is successful*/
        List<OrderItem> orderItems = orderItemRepository.findSuccessfulOrderItemsByUserId(user.getUserId());

        // Prepare the response map
        Map<String, Object> response = new HashMap<>();
        response.put("username", user.getUsername());
        response.put("role", user.getRole()); // Directly use the role as it is an enum mapped to a string
        //"username" → Name of the logged-in user
        //"role" → Their role (e.g., CUSTOMER, ADMIN)

        // Transform order items into a list of product details
        List<Map<String, Object>> products = new ArrayList<>();
        //We’ll store each product (ordered item) in a map and add it to this list.
        for (OrderItem item : orderItems) {
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            if (product == null) {
                continue; // Skip if the product does not exist
                //It fetches each Product linked with that OrderItem.
                //If a product was deleted or missing, it skips that item.
            }

            // Fetch the product image (if available)
            List<ProductImage> images = productImageRepository.findByProduct_ProductId(product.getProductId());
            String imageUrl = images.isEmpty() ? null : images.get(0).getImageUrl();

            //Gets all images for that product.
            //
            //If no images found, imageUrl will be null.
            //
            //Otherwise, it uses the first image.

            // Create a product details map
            Map<String, Object> productDetails = new HashMap<>();
            productDetails.put("order_id", item.getOrder().getOrderId());
            productDetails.put("quantity", item.getQuantity());
            productDetails.put("total_price", item.getTotalPrice());
            productDetails.put("image_url", imageUrl);
            productDetails.put("product_id", product.getProductId());
            productDetails.put("name", product.getName());
            productDetails.put("description", product.getDescription());
            productDetails.put("price_per_unit", item.getPricePerUnit());

            products.add(productDetails);
        }

        // Add the products list to the response
        response.put("products", products);

        return response;
    }
}
