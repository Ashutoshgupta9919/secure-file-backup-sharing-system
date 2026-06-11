package com.securebackup.service;

import com.securebackup.entity.User;
import com.securebackup.repository.UserRepository;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, User> loggedInUsers = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String signup(String username, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }

        String encryptedPassword = passwordEncoder.encode(password);
        User user = new User(username, encryptedPassword);
        userRepository.save(user);

        return "Signup successful";
    }

    public String login(String username, String password) {
        Optional<User> optionalUser = userRepository.findByUsername(username);

        if (optionalUser.isEmpty()) {
            throw new RuntimeException("Invalid username or password");
        }

        User user = optionalUser.get();
        boolean passwordMatched = passwordEncoder.matches(password, user.getPassword());

        if (!passwordMatched) {
            throw new RuntimeException("Invalid username or password");
        }

        // This simple token is stored in memory. User needs to login again after server restart.
        String token = UUID.randomUUID().toString();
        loggedInUsers.put(token, user);

        return token;
    }

    public User getUserFromToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Please login first");
        }

        String token = authorizationHeader.substring(7);
        User user = loggedInUsers.get(token);

        if (user == null) {
            throw new RuntimeException("Session expired. Please login again");
        }

        return user;
    }
}
