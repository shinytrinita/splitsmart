package com.splitsmart.service;

import com.splitsmart.model.User;
import com.splitsmart.repository.UserRepository;
import com.splitsmart.util.ValidationUtil;
import com.splitsmart.util.PasswordUtil;
import java.util.Locale;

public class AuthService {

    private final UserRepository repository;

    public AuthService(UserRepository repository) {
        this.repository = repository;
    }

    public User register(String name, String email,
                         String phone, String password) {

        name = name.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        phone = phone.trim();

        if (!ValidationUtil.isValidName(name)) {
            throw new IllegalArgumentException("Invalid name.");
        }

        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email.");
        }

        if (!ValidationUtil.isValidPhone(phone)) {
            throw new IllegalArgumentException("Invalid mobile number.");
        }

        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException(
                "Password must contain 8-128 characters, uppercase, " +
                "lowercase, number and special character."
            );
        }

        if (repository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                "Email is already registered."
            );
        }

        if (repository.existsByPhone(phone)) {
            throw new IllegalArgumentException(
                "Mobile number is already registered."
            );
        }

        String hash = PasswordUtil.hashPassword(password);

        User user = new User(name, email, phone, hash);
        repository.save(user);

        return user;
    }

    public User login(String email, String password) {

        User user = repository.findByEmail(email.trim());

        if (user == null ||
            !PasswordUtil.verifyPassword(
                password, user.getPasswordHash())) {

            throw new IllegalArgumentException(
                "Invalid email or password."
            );
        }

        return user;
    }
}