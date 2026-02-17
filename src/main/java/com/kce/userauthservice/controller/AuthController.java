package com.kce.userauthservice.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.kce.userauthservice.entity.User;
import com.kce.userauthservice.repository.UserRepository;
import com.kce.userauthservice.service.UserService;
import com.kce.userauthservice.util.JwtUtil;	

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final  UserRepository userRepository ;

    public AuthController(UserService userService , UserRepository userRepository ,PasswordEncoder passwordEncoder  ) {
     this.userRepository = userRepository;
    this.passwordEncoder  = passwordEncoder ;
     this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody Map<String, String> body) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.registerPatient(body));
    }

    @PostMapping("/admin/create-user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> createUser(@RequestBody Map<String, String> body) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createUserByAdmin(body));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(userService.login(body));
    }

//    @PostMapping("/bootstrap-admin")
//    public String bootstrapAdmin() {
//
//        if (userRepository.findByEmail("vijith12@gmail.com").isPresent()) {
//            return "Admin already exists";
//        }
//
//      
//		User admin = User.builder()
//                .username("vijith") // 🔥 Add this
//                .email("vijith12@gmail.com")
//                .password(passwordEncoder.encode("vijith1234"))
//                .role("ROLE_ADMIN") // Must include ROLE_
//                .build();
//
//        userRepository.save(admin);
//
//        return "Admin created successfully";
//    }


}
