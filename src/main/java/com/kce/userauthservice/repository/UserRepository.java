package com.kce.userauthservice.repository;



import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kce.userauthservice.entity.User;



public interface UserRepository extends JpaRepository<User , Long> {

   Optional<User> findByEmail(String email);
}
