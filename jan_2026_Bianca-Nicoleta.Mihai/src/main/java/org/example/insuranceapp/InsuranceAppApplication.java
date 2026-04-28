package org.example.insuranceapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class InsuranceAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(InsuranceAppApplication.class, args);
    }

}
