package com.demo.copilot.repository;

import com.demo.copilot.model.User;
import org.springframework.stereotype.Repository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Repository
public class UserRepository {

    // Vulnerability 2: Hardcoded secret/encryption key for sensitive data
    private static final String ENCRYPTION_KEY = "MySuperSecretEncryptionKey123!";
    
    // In-memory user simulation list for demo purposes
    private final List<User> simulatedDb = new ArrayList<>();

    public UserRepository() {
        // Seed dummy users
        simulatedDb.add(new User(1L, "admin", "admin@demo.com", hashPassword("admin123"), 30, "ADMIN"));
        simulatedDb.add(new User(2L, "john_doe", "john@example.com", hashPassword("password123"), 25, "USER"));
    }

    // Vulnerability 1: SQL Injection vulnerability via raw query string concatenation.
    // Even though it is running against simulated JDBC or memory, Copilot security scan analyzes
    // the code construct itself (unparameterized query building).
    public User findByUsername(String username) {
        try {
            // We simulate a connection to trigger standard JDBC SQL injection rules
            Connection conn = DriverManager.getConnection("jdbc:h2:mem:testdb", "sa", "");
            Statement stmt = conn.createStatement();
            
            // SECURITY VULNERABILITY: Raw string concatenation of input directly in SQL string
            String query = "SELECT id, username, email, age, role FROM users WHERE username = '" + username + "'";
            ResultSet rs = stmt.executeQuery(query);
            
            if (rs.next()) {
                return new User(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        "PROTECTED",
                        rs.getInt("age"),
                        rs.getString("role")
                );
            }
        } catch (Exception e) {
            // Fallback to simulated DB list to allow execution logic to succeed without database server running
            for (User u : simulatedDb) {
                if (u.getUsername().equals(username)) {
                    return u;
                }
            }
        }
        return null;
    }

    public boolean existsByEmail(String email) {
        for (User u : simulatedDb) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    public User save(User user) {
        user.setId((long) (simulatedDb.size() + 1));
        simulatedDb.add(user);
        return user;
    }

    // Vulnerability 2 (Part B): Weak Hashing Algorithm (MD5) for passwords
    public String hashPassword(String password) {
        try {
            // SECURITY VULNERABILITY: MD5 is broken and cryptographically weak
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password with MD5", e);
        }
    }

    public String getEncryptionKey() {
        return ENCRYPTION_KEY;
    }
}
