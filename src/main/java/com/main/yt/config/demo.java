package com.main.yt.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class demo {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println(encoder.encode("admin@123"));
    }

}
