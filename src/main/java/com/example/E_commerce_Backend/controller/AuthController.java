package com.example.E_commerce_Backend.controller;


import com.example.E_commerce_Backend.dto.LoginRequest;
import com.example.E_commerce_Backend.entities.User;
import com.example.E_commerce_Backend.services.AuthServices;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}, allowCredentials = "true")
/*
    Allows your frontend (React app at http://localhost:5174) to make API calls to this backend.
    allowCredentials = "true" means the backend accepts cookies or authorization headers from that frontend.
*/
@RequestMapping("/api/auth")
// Defines a base URL path for all endpoints inside this controller.

public class AuthController {

    private final AuthServices authService;

    public AuthController(AuthServices authService) {
        /*
            AuthServices is a service class that handles authentication logic (like verifying users, generating tokens, etc.).
            Spring automatically injects (@Autowired by constructor) an instance of this class when it creates the controller.
            This is Constructor-based Dependency Injection.

            ✅ Why used:
            Makes your controller independent from the service implementation.
            Easy to test, replace, or mock in the future.
        */
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        /*
            @RequestBody LoginRequest loginRequest
            Maps the JSON body from the frontend into a Java object (LoginRequest DTO).

            HttpServletResponse response.
            Used to manually set cookies or headers in the HTTP response
        */

        try {
            // 1. Authenticate user credentials
            User user = authService.authenticate(loginRequest.getUsername(), loginRequest.getPassword());
        /*
            Calls your service layer (AuthServices) to check username + password in the database.
            If correct, returns the User object;
            otherwise, throws an exception → caught in catch (RuntimeException e) below.
        */


            // 2. Generate or retrieve JWT
            String token = authService.generateToken(user);
            /*
                Calls a method that creates a JWT (JSON Web Token) for the user.
                JWT is like a secure ID card that stores user info (username, role, expiry).
                It is digitally signed (cryptographically) so that it can’t be tampered with.
            */

            // 3. Create and configure the "authToken" Cookie
            Cookie cookie = new Cookie("authToken", token);
            cookie.setHttpOnly(true); // Prevents JavaScript from reading the cookie → protects against XSS (Cross-Site Scripting) attacks.
            cookie.setSecure(false); // Set TRUE when deploying HTTPS
            cookie.setMaxAge(3600);
            cookie.setPath("/"); // This tells the browser which URLs can access this cookie.
            //The cookie is sent only when requests go to /api/auth/...
            cookie.setDomain("localhost");
        /*
            Tells the browser which domain the cookie belongs to.
            Here: "localhost" → means the cookie only works when visiting your local backend.
        */


            response.addCookie(cookie); // Send it
        /*
         This adds the cookie to the HTTP response.
         When the browser receives the response, it will store the cookie.
         So the next time your frontend sends a request to the backend,
         the browser automatically includes this cookie like this:

         Then your backend can read it and recognize the user.
        */

            return ResponseEntity.ok(Map.of(
                    "message", "Login Successful",
                    "username", user.getUsername(),
                    "role", user.getRole().name()
                    //ResponseEntity.ok() → returns HTTP 200 with this JSON.
            ));


            //Error Handling-------------------------------------------
        } catch (RuntimeException e) {
            // 7. Handle authentication failure
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
            //Map.of(...) is a shortcut method in Java to quickly create a small Map (key–value pair).

            /*
            Step 2: Why .body(...) is written
            .body(...) is used to tell Spring Boot:
            “This is the data I want to send back in the HTTP response.”
            So inside .body(...), we put the object (data) that we want the frontend to receive.*/
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {

        try {
            // Clear the cookie
            Cookie cookie = new Cookie("authToken", null);
            cookie.setHttpOnly(true);
            cookie.setSecure(false); // true in production
            cookie.setPath("/");
            cookie.setMaxAge(0); // deletes cookie
            response.addCookie(cookie);

            return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Logout failed");
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}


//            //Add Header (Optional)
//            // 4. Optional: Add the token as a Set-Cookie header explicitly (useful for debugging/clients)
//            response.addHeader("Set-Cookie", String.format("authToken=%s; HttpOnly; Path=/; Max-Age=3600; SameSite=None", token));
//            //This explicitly sets the cookie using HTTP headers (extra step).
//            //Often used to debug or ensure the cookie is properly added.
