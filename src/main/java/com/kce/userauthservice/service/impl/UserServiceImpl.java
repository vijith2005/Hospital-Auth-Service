package com.kce.userauthservice.service.impl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.kce.userauthservice.entity.User;
import com.kce.userauthservice.repository.UserRepository;
import com.kce.userauthservice.service.UserService;
import com.kce.userauthservice.util.CustomException;
import com.kce.userauthservice.util.JwtUtil;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

  

    @Override
    public String createUserByAdmin(Map<String, String> body) {

        String username = body.get("username");
        String email = body.get("email");
        String password = body.get("password");
        String role = body.get("role");

        if (username == null || email == null || password == null || role == null) {
            throw new CustomException("All fields are required");
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new CustomException("Email already exists");
        }

        // Ensure role starts with ROLE_
        if (!role.startsWith("ROLE_")) {
            role = "ROLE_" + role;
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(role)
                .build();

        userRepository.save(user);

        return "User created with role " + role;
    }

 

    @Override
    public String registerPatient(Map<String, String> body) {

        String username = body.get("username");
        String email = body.get("email");
        String password = body.get("password");

        if (username == null || email == null || password == null) {
            throw new CustomException("All fields are required");
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new CustomException("Email already exists");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role("ROLE_PATIENT")
                .build();

        userRepository.save(user);

        return "Patient registered successfully";
    }

 

    @Override
    public Map<String, String> login(Map<String, String> body) {

        String email = body.get("email");
        String password = body.get("password");

        if (email == null || password == null) {
            throw new CustomException("Email and password are required");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException("Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new CustomException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getUserid()
        );

        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("role", user.getRole());

        return response;
    }

   

    @Override
    public User createUser(User user) {

        if (user.getEmail() == null || user.getPassword() == null) {
            throw new RuntimeException("Email and Password are required");
        }

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
        	throw new CustomException("Email already exists");

        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

   
    @Override
    public User getUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User Not Found with id: " + id));
    }
}
