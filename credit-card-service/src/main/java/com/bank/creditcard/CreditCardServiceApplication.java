package com.bank.creditcard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/** Credit Card Service - Manages credit cards, transactions and reports. */
@SpringBootApplication
@EnableDiscoveryClient
public class CreditCardServiceApplication {

    /**
     * Application entry point.
     * @param args command line arguments
     */
    public static void main(final String[] args) {
        SpringApplication.run(CreditCardServiceApplication.class, args);
    }
}
