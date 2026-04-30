package com.example.microblog.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Run this main method to generate a BCrypt hash for your password.
 * Copy the output to the BLOG_BCRYPT_PASSWORD environment variable.
 */
public class PasswordGen {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: PasswordGen <password>");
            return;
        }
        String password = args[0];
        System.out.println(new BCryptPasswordEncoder().encode(password));
    }
}
