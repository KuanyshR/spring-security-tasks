package com.example.secretproviders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SecretProvidersApplication {
    public static void main(String[] args) {
        SpringApplication.run(SecretProvidersApplication.class, args);
    }
}
