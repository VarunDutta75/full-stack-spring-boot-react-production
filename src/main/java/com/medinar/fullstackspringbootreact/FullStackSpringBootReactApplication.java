package com.medinar.fullstackspringbootreact;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class FullStackSpringBootReactApplication {

    public static void main(String[] args) {
        SpringApplication.run(FullStackSpringBootReactApplication.class, args);
    }

}
