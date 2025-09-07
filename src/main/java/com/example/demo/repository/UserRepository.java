package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional; // ✅ 1. IMPORT OPTIONAL

// ✅ 2. CHANGE THE PRIMARY KEY TYPE FROM Long TO String
public interface UserRepository extends JpaRepository<User, String> {

    // ✅ 3. CHANGE THE RETURN TYPE TO Optional<User> FOR SAFER CODE
    // Spring Data JPA understands this method name and will generate the query automatically.
    Optional<User> findByUsername(String username);
}