package com.example.E_commerce_Backend.services;

import com.example.E_commerce_Backend.entities.JWTToken;
import com.example.E_commerce_Backend.entities.User;
import com.example.E_commerce_Backend.repository.JWTTokenRepository;
import com.example.E_commerce_Backend.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;

@Service
public class AuthServices {

    private final Key SIGNING_KEY;  //A secret cryptographic key used to sign JWT tokens. // SIGNING_KEY ITS LIKES TO USE SECRET PASSWORD
    // Let’s say you create this token:
    /*{ "username": "anurag", "role": "USER" } */

    //You sign it using your SIGNING_KEY 🔑
    //Now the token becomes something like this:

    //eyJhbGciOiJIUzUxMiJ9.eyJ1c2VybmFtZSI6ImFudXJhZyIsInJvbGUiOiJVU0VSIn0.n4ja-kM7K...
    //If someone tries to change "role": "USER" → "role": "ADMIN",
    //then the signature won’t match anymore, and your server will reject it 🚫

    private final UserRepository userRepository; //For accessing user data from the database.
    private final JWTTokenRepository jwtTokenRepository; //For saving and retrieving JWT tokens.
    private final BCryptPasswordEncoder passwordEncoder; //For saving and retrieving JWT tokens.

    public AuthServices(UserRepository userRepository,
                        JWTTokenRepository jwtTokenRepository,
                        @Value("${jwt.secret}") String jwtSecret) {
          /*
            Spring automatically gives values for:
            userRepository and jwtTokenRepository (beans created by Spring Data JPA)
            jwtSecret → value read from your application.properties file.
          */

        this.userRepository = userRepository;
        this.jwtTokenRepository = jwtTokenRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();

        if (jwtSecret.getBytes(StandardCharsets.UTF_8).length < 64) {
            throw new IllegalArgumentException("JWT_SECRET must be at least 64 bytes for HS512.");
        }

        //Generate signing key
        //Converts the secret string into a cryptographic signing key used to create/verify JWTs.
        this.SIGNING_KEY = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));

        //Storing references to use later.
    }


    public User authenticate(String username, String password) {
        //Looks for a user in the database by username.
        // If not found → throws an error (“Invalid username or password”).
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Invalid Username"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            //Compares raw password (entered by user) with the encrypted password stored in DB.
            //If it doesn’t match → throw an error.
            //✅ If everything is correct → returns the user object.
            throw new RuntimeException("Invalid Password");
        }
        return user;
    }

    // ✅ Generate or Reuse Token
    // First, check if this user already has a saved token.
    public String generateToken(User user) {
        // If user already has a valid (not expired) token:
        // Check if an existing token is present and not expired
        LocalDateTime now = LocalDateTime.now();
        JWTToken existingToken = jwtTokenRepository.findByUserId(user.getUserId());

        if (existingToken != null && now.isBefore(existingToken.getExpiresAt())) {
            //Reuse that token (no need to create new one every time).
            return existingToken.getToken();
        }

        //Create new token
        String newToken = generateNewToken(user);
            // Delete old token if it exists (even if expired)
            // Delete old token (if any).
            // Create a fresh one.
            // Save the new token in the DB.

        if (existingToken != null) {
            jwtTokenRepository.delete(existingToken);
        }
        // Save the new token
        saveToken(user, newToken);
        return newToken;
    }

    // How New Token is Created
    private String generateNewToken(User user) {
        return Jwts.builder()
                .setSubject(user.getUsername())// Adds username in token payload.
                .claim("role", user.getRole().name()) //Adds the user’s role (like ADMIN, USER). BECAUSE ITS ENUM THAT'S WHY WE GIVE TO name().
                .setIssuedAt(new Date()) //When token is created.
                .setExpiration(new Date(System.currentTimeMillis() + 3600000)) // Token will expire after 1 hour.
                .signWith(SIGNING_KEY, SignatureAlgorithm.HS512) //Signs token using your secure key.
                .compact(); //Converts everything into a string (final JWT).
    }



    //Save Token in Database
    public void saveToken(User user, String token) {
        JWTToken jwtToken = new JWTToken(user, token, LocalDateTime.now().plusHours(1));
        //Creates a JWTToken object with:
        //The user
        //The token string
        //Expiration time (1 hour from now)
        //Saves it in DB so you can verify or invalidate later.
        jwtTokenRepository.save(jwtToken);
    }



    // ✅ Logout → Delete Token From DB
    public void logout(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User Not Found"));
        jwtTokenRepository.deleteByUserId(user.getUserId());
    }



    // ✅ Validate Token
    /**
     The method starts and prints a log to the console.
     It takes a JWT token (string) that the frontend sends (e.g., in the request header).
     */
    public boolean validateToken(String token) {
        try {
            // Parse and validate the token signature
            Jwts.parserBuilder().setSigningKey(SIGNING_KEY).build().parseClaimsJws(token);
            /**
             This line parses and validates the token using the secret key (SIGNING_KEY).
             If the token was changed, expired, or signed with a wrong key, it will throw an exception here.


             A JWT has 3 parts:
             header.payload.signature

             The signature is verified here using your SIGNING_KEY.

             If this step passes → ✅ The token is validly signed.
             */

            // Check if the token exists in the database and is not expired
            Optional<JWTToken> jwtToken = jwtTokenRepository.findByToken(token);
            if (jwtToken.isPresent()) {
                System.err.println("Token Expiry: " + jwtToken.get().getExpiresAt());
                System.err.println("Current Time: " + LocalDateTime.now());
                return jwtToken.get().getExpiresAt().isAfter(LocalDateTime.now());
            }
            return false;

                    /*
                    This line searches your database table (JWTToken) to find the token.
                    If the token exists, it will return it wrapped in an Optional.
                    The database might store info like:
                    token string
                    userId (who owns it)
                    expiresAt (when it will expire)
                    */

        } catch (Exception e) {
            return false;
        }
    }

    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SIGNING_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody()// Extracts the claims (data) from token
                .getSubject();// returns that username stored in the token.
    }
}



    //. Overall Flow
    //
    //When a user logs in:
    //
    // 1. User enters username + password.
    //
    // 2. Controller calls authService.authenticate(username, password).
    //
    // 3. If valid → generateToken(user) runs.
    //
    // 4. A JWT token is created or reused.
    //
    // 5. The token is saved in DB.
    //
    // 6. The token is sent back to the frontend (React, for example).


    //Example Response to Frontend

    /*{
      "message": "Login successful",
      "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJhbnVyYWciLCJyb2xlIjoiVVNFUiJ9..."
    }
    */
