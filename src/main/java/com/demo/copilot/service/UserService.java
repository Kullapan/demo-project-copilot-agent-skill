package com.demo.copilot.service;

import com.demo.copilot.model.User;
import com.demo.copilot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

@Service
public class UserService {

    private static final Logger logger = Logger.getLogger(UserService.class.getName());

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Registers a new user. Performs business validations:
     * 1. Checks if the user is at least 18 years old.
     * 2. Checks if the email is already registered in the system.
     * 3. Hashes the user password.
     * 4. Persists the user in the repository.
     * 5. Triggers a welcome notification email workflow.
     */
    public User registerUser(User user) {
        logger.info("Starting user registration workflow for username: " + user.getUsername());

        // Step 1: Validate age requirement (must be 18+)
        if (user.getAge() < 18) {
            logger.warning("Registration failed: User is underage (" + user.getAge() + ")");
            throw new IllegalArgumentException("User must be at least 18 years old to register.");
        }

        // Step 2: Validate unique email address
        if (userRepository.existsByEmail(user.getEmail())) {
            logger.warning("Registration failed: Email already exists: " + user.getEmail());
            throw new IllegalArgumentException("An account with this email address already exists.");
        }

        // Step 3: Hash password using the repository's cryptographic utility
        String hashedPassword = userRepository.hashPassword(user.getPassword());
        user.setPassword(hashedPassword);
        user.setRole("USER"); // Default role

        // Step 4: Persist the user entity
        User savedUser = userRepository.save(user);
        logger.info("User details saved successfully. Assigned ID: " + savedUser.getId());

        // Step 5: Trigger notification dispatch
        sendWelcomeNotification(savedUser);

        return savedUser;
    }

    /**
     * Updates an existing user's information.
     */
    public User updateUser(String username, User updatedInfo) {
        logger.info("Starting user profile update workflow for: " + username);

        User existingUser = userRepository.findByUsername(username);
        if (existingUser == null) {
            throw new IllegalArgumentException("User not found: " + username);
        }

        // Business rule: Age cannot be updated to less than 18
        if (updatedInfo.getAge() < 18) {
            throw new IllegalArgumentException("Invalid age configuration.");
        }

        existingUser.setEmail(updatedInfo.getEmail());
        existingUser.setAge(updatedInfo.getAge());
        
        if (updatedInfo.getPassword() != null && !updatedInfo.getPassword().isEmpty()) {
            existingUser.setPassword(userRepository.hashPassword(updatedInfo.getPassword()));
        }

        User savedUser = userRepository.save(existingUser);
        logger.info("User profile updated successfully.");
        return savedUser;
    }

    /**
     * Simulated external workflow step. This represents an outgoing integration
     * that would be traced by the codebase knowledge tool.
     */
    private void sendWelcomeNotification(User user) {
        logger.info("Initiating welcome email workflow. Dispatching SMTP message to: " + user.getEmail());
        
        // Mocking SMTP protocol handler
        String smtpHost = "smtp.demo-mailserver.local";
        int port = 25;
        
        logger.fine("Connecting to " + smtpHost + ":" + port + "...");
        logger.info("Welcome email successfully sent to user " + user.getUsername() + " (" + user.getEmail() + ")");
    }
}
