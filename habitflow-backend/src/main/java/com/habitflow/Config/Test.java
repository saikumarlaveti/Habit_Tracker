package com.habitflow.Config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


    public class Test {

        public static void main(String[] args) {

            PasswordEncoder passwordEncoder =
                    new BCryptPasswordEncoder();

            String rawPassword = "Rahul@123";

            String encodedPassword =
                    passwordEncoder.encode(rawPassword);

            System.out.println("Encoded Password: " + encodedPassword);

            System.out.println(
                    "Correct Password Matches: " +
                            passwordEncoder.matches(rawPassword, encodedPassword)
            );

            System.out.println(
                    "Wrong Password Matches: " +
                            passwordEncoder.matches("WrongPassword", encodedPassword)
            );
        }
    }

