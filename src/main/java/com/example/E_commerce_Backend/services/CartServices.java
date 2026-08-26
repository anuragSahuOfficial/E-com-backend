package com.example.E_commerce_Backend.services;




import com.example.E_commerce_Backend.entities.CartItem;
import com.example.E_commerce_Backend.entities.Product;
import com.example.E_commerce_Backend.entities.ProductImage;
import com.example.E_commerce_Backend.entities.User;
import com.example.E_commerce_Backend.repository.CartRepository;
import com.example.E_commerce_Backend.repository.ProductImageRepository;
import com.example.E_commerce_Backend.repository.ProductRepository;
import com.example.E_commerce_Backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CartServices {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    public void addToCart(int userId, int productId, int quantity) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));

        Optional<CartItem> existingItem = cartRepository.findByUserAndProduct(userId, productId);

        if(existingItem.isPresent()){
            CartItem cartItem = existingItem.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        }else {
            CartItem newItem = new CartItem(user, product, quantity);
            cartRepository.save(newItem);
        }
    }

    public int getCartItemCount(int userId){
        return cartRepository.countTotalItems(userId);
    }

    // Get Cart Items for a User

    public Map<String, Object> getCartItems(int userId){

        //Fetch the cart items for the user with product details

        List<CartItem> cartItems = cartRepository.findCartItemsWithProductDetails(userId);

        //create a response map to hold the cart details

        Map<String,Object> response = new HashMap<>();
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("USER DOSE NOT EXIST"));
        response.put("Username" , user.getUsername());
        response.put("role", user.getRole().name()); // because its enum.

        // List to hold the product details

        List<Map<String, Object>> products = new ArrayList<>();
        int overAllTotalPrice = 0;

        for(CartItem cartItem : cartItems){
            Map<String , Object> productDetails = new HashMap<>();

            // Get product details

            Product product = cartItem.getProduct();

            // Fetch product images

            List<ProductImage> productImages = productImageRepository.findByProduct_ProductId(product.getProductId());
            String imageUrl = productImages.get(0).getImageUrl();

            // Populate product details

            productDetails.put("productId", product.getProductId());
            productDetails.put("image_url", imageUrl);
            productDetails.put("name", product.getName());
            productDetails.put("description", product.getDescription());
            productDetails.put("price_per_unit", product.getPrice());
            productDetails.put("quantity", cartItem.getQuantity());
            productDetails.put("total_price", cartItem.getQuantity() * product.getPrice().doubleValue());

            // Add to products list
            products.add(productDetails);

            // update overall total price
            overAllTotalPrice += cartItem.getQuantity() * product.getPrice().doubleValue();

        }
            // Prepare the final cart response
            Map<String, Object> cart = new HashMap<>();
            cart.put("product", products);
            cart.put("overall_total_price", overAllTotalPrice);

            response.put("cart",cart);

        return response;
    }

    public void updateCartItemQuantity(int userId, int productId, int quantity){
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));

        Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // Fetch cart item for this userId and productId

        Optional<CartItem> existingItem = cartRepository.findByUserAndProduct(userId,productId);

        if(existingItem.isPresent()){
            CartItem cartItem = existingItem.get();
            if(quantity == 0){
                deleteItem(userId,productId);
            } else {
                cartItem.setQuantity(quantity);
                cartRepository.save(cartItem);
            }
        }
    }

    // Deletion query written---------------------

    public void deleteItem(int userId, int productId){
        cartRepository.deleteCartItem(userId,productId);
    }
}

