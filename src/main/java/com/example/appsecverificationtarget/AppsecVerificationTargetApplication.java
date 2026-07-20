package com.example.appsecverificationtarget;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.example.appsecverificationtarget")
@EnableJpaRepositories(basePackages = "com.example.appsecverificationtarget", considerNestedRepositories = true)
public class AppsecVerificationTargetApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppsecVerificationTargetApplication.class, args);
    }
}
