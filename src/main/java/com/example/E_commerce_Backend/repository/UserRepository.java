package com.example.E_commerce_Backend.repository;


import com.example.E_commerce_Backend.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    //This method automatically creates another query:
    Optional<User> findByEmail(String email);
    //Optional<User> → which means result may or may not exist (helps prevent null errors)

    Optional<User> findByUsername(String username);



}


