package com.jay.whatsapp.service;

import com.jay.whatsapp.entity.User;
import com.jay.whatsapp.repository.AuthRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final AuthRepository authRepository;

    public AuthService(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public String login(String email, String password) {

        Optional<User> user = authRepository.findByEmail(email);

        if(user.isEmpty()){
            return "User Not Found";
        }

        if(!user.get().getPassword().equals(password)){
            return "Wrong Password";
        }

        return "Welcome " + user.get().getName();

    }

}