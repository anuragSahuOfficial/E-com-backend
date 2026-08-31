package com.example.E_commerce_Backend.controller;

import com.example.E_commerce_Backend.entities.OrderItem;
import com.example.E_commerce_Backend.entities.User;
import com.example.E_commerce_Backend.repository.UserRepository;
import com.example.E_commerce_Backend.services.PaymentServices;
import com.razorpay.RazorpayException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}, allowCredentials = "true")
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentServices paymentService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/create")
    public ResponseEntity<String> createPaymentOrder(
            @RequestBody Map<String, Object> requestBody,
            HttpServletRequest request) {

        try {
            // Fetch authenticated user
            User user = (User) request.getAttribute("authenticatedUser");
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "User not authenticated").toString());
            }

            // Extract totalAmount and cartItems from the request body
            BigDecimal totalAmount = new BigDecimal(requestBody.get("totalAmount").toString());
            List<Map<String, Object>> cartItemsRaw = (List<Map<String, Object>>) requestBody.get("cartItems");

            // Convert cartItemsRaw to List<OrderItem>

            List<OrderItem> cartItems = new ArrayList<>();

            for (Map<String, Object> item : cartItemsRaw) {
                OrderItem orderItem = new OrderItem();
                orderItem.setProductId((Integer) item.get("productId"));
                orderItem.setQuantity((Integer) item.get("quantity"));


                BigDecimal pricePerUnit = new BigDecimal(item.get("price").toString());
                orderItem.setPricePerUnit(pricePerUnit);

                orderItem.setTotalPrice(pricePerUnit.multiply(BigDecimal.valueOf((Integer) item.get("quantity"))));

                cartItems.add(orderItem);
            }

            // Call the payment service to create a Razorpay order
            String razorpayOrderId = paymentService.createOrder(user.getUserId(), totalAmount, cartItems);

            return ResponseEntity.ok(razorpayOrderId);

            } catch(RazorpayException e){
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("error", "Error creating Razorpay order: " + e.getMessage()).toString());
            } catch(Exception e){
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Invalid request data: " + e.getMessage()).toString());
            }
        }


        @PostMapping("/verify")
        public ResponseEntity<String> verifyPayment (@RequestBody Map < String, Object > requestBody, HttpServletRequest
        request){
            try {
                // Fetch authenticated user
                User user = (User) request.getAttribute("authenticatedUser");
                if (user == null) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
                }
                int userId = user.getUserId();
                // Extract Razorpay payment details from the request body
                String razorpayOrderId = (String) requestBody.get("razorpayOrderId");
                String razorpayPaymentId = (String) requestBody.get("razorpayPaymentId");
                String razorpaySignature = (String) requestBody.get("razorpaySignature");

                // Call the payment service to verify the payment
                boolean isVerified = paymentService.verifyPayment(razorpayOrderId, razorpayPaymentId, razorpaySignature, userId);

                if (isVerified) {
                    return ResponseEntity.ok("Payment verified successfully");
                } else {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Payment verification failed");
                }
            } catch (Exception e) {
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error verifying payment: " + e.getMessage());
        }
    }
}