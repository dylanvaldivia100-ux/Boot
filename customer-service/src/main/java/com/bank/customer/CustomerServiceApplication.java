package com.bank.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/** Customer Service - Manages personal and business bank customers. */
@SpringBootApplication
@EnableDiscoveryClient
public class CustomerServiceApplication {

    /**
     * Application entry point.
     * @param args command line arguments
     */
    public static void main(final String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }
}
