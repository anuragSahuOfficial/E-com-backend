package com.example.E_commerce_Backend.services;

import com.example.E_commerce_Backend.entities.User;
import com.example.E_commerce_Backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServices {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    // userRepository → used to interact with the database.
    // passwordEncoder → used to encrypt (hash) passwords before saving.

    @Autowired
    public UserServices(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        // It also creates a new BCryptPasswordEncoder() instance used for encoding passwords.

        // Because we should never store plain text passwords in the database.
    }

    // This method is used to register a new user
    public User registerUser(User user) {
        // Check if username or email already exists
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username is already taken");
        }

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email is already registered");
        }

        // Encode password before saving
        // Before saving, we encrypt the password so that it is stored in a secure form
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Save the user
        // Now the user object is saved into the database.
        return userRepository.save(user);
    }
}
