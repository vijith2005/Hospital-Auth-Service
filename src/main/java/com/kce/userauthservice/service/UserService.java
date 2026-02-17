package com.kce.userauthservice.service;

import java.util.Map;
import com.kce.userauthservice.entity.User;

public interface UserService {

    User createUser(User user);

    User getUserById(Long id);

    String registerPatient(Map<String, String> body);

    String createUserByAdmin(Map<String, String> body);

    Map<String, String> login(Map<String, String> body);
}
