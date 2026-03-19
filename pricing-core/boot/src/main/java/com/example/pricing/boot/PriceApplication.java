package com.example.pricing.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EntityScan(basePackages = "com.example.pricing.adapter.out.persistence.jpa")
@EnableJpaRepositories(basePackages = "com.example.pricing.adapter.out.persistence.jpa")
@SpringBootApplication(scanBasePackages = "com.example.pricing")
public class PriceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PriceApplication.class, args);
    }

}
