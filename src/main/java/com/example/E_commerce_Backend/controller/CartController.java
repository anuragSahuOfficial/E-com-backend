package com.example.E_commerce_Backend.controller;

import com.example.E_commerce_Backend.entities.User;
import com.example.E_commerce_Backend.repository.UserRepository;
import com.example.E_commerce_Backend.services.CartServices;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}, allowCredentials = "true")
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartServices cartService;

    @Autowired
    private UserRepository userRepository;

    /**
     * ✔ Fetch cart item count for logged-in user
     */
    @GetMapping("/items/count")
    public ResponseEntity<Integer> getCartItemCount(HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(0);
        }

        int count = cartService.getCartItemCount(user.getUserId());
        return ResponseEntity.ok(count);
    }

    /**
     * ✔ Fetch all cart items for logged-in user
     */
    @GetMapping("/items")
    public ResponseEntity<Map<String, Object>> getCartItems(HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        Map<String, Object> cartItems = cartService.getCartItems(user.getUserId());
        return ResponseEntity.ok(cartItems);
    }

    /**
     * ✔ Add item to cart for logged-in user
     */
    @PostMapping("/add")
    public ResponseEntity<Void> addToCart(HttpServletRequest request,
                                          @RequestBody Map<String, Object> body) {

        User user = (User) request.getAttribute("authenticatedUser");
        System.out.println("Authenticated user in CartController: " + user);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        int productId = (int) body.get("productId");
        int quantity = body.containsKey("quantity") ? (int) body.get("quantity") : 1;

        cartService.addToCart(user.getUserId(), productId, quantity);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * ✔ Update cart item quantity
     */
    @PutMapping("/update")
    public ResponseEntity<Void> updateCartItemQuantity(
            HttpServletRequest request,
            @RequestBody Map<String, Object> body) {

        User user = (User) request.getAttribute("authenticatedUser");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        int productId = (int) body.get("productId");
        int quantity = (int) body.get("quantity");

        cartService.updateCartItemQuantity(user.getUserId(), productId, quantity);
        return ResponseEntity.ok().build();
    }

    /**
     * ✔ Delete item from cart
     */
    @DeleteMapping("/delete")
    public ResponseEntity<Void> deleteCartItem(
            HttpServletRequest request,
            @RequestBody Map<String, Object> body) {

        User user = (User) request.getAttribute("authenticatedUser");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        int productId = (int) body.get("productId");

        cartService.deleteItem(user.getUserId(), productId);
        return ResponseEntity.noContent().build();
    }
}
