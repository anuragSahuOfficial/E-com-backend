package com.example.E_commerce_Backend.controller;


import com.example.E_commerce_Backend.entities.User;
import com.example.E_commerce_Backend.services.UserServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/*
 This tells Spring Boot that this class is a REST API controller.
 It means methods inside this class will return data in JSON format.
*/
@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}, allowCredentials = "true")
/*
  Allows CORS request from your frontend (React, running on port 5173).
  allowCredentials = true means browser can send cookies / auth headers.
 */
@RequestMapping("/api/users")
public class UserController {

    private final UserServices userService;
    // Declares a variable to access methods present in UserServices.
    // final means it cannot be changed once assigned

    @Autowired
    public UserController(UserServices userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    /*
    Defines a function named registerUser.
    @RequestBody maps JSON request body to the User object.
    ResponseEntity<?> means it can return any type of response
    */
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        try {
            User registeredUser = userService.registerUser(user);
            /*
                Calls the registerUser method from UserServices.
                This performs registration logic (save to DB, validations, etc.).
                The returned saved user is stored in registeredUser
            */
            return ResponseEntity.ok(Map.of("message", "User registered successfully", "user", registeredUser));
            // Sends HTTP 200 response.
            //Sends a JSON response containing:
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
            //Sends HTTP 400 error response with message:
        }
    }
}
