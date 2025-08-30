package com.aurionpro.urnresolver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.aurionpro.urnresolver")

public class UrnResolverApplication {
    public static void main(String[] args) {
        SpringApplication.run(UrnResolverApplication.class, args);
    }
}
