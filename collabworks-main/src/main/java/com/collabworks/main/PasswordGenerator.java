package com.collabworks.main;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String password = "Admin123";

        String encryptedPassword = encoder.encode(password);

        System.out.println(encryptedPassword);

    }
}