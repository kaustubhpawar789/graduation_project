package com.swiggy.discover;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SwiggyDiscoverApplication {

    public static void main(String[] args) {
        SpringApplication.run(SwiggyDiscoverApplication.class, args);
    }
}
