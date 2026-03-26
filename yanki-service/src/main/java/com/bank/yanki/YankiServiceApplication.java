package com.bank.yanki;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Yanki mobile wallet microservice entry point. */
@SpringBootApplication
public class YankiServiceApplication {

    /**
     * Application entry point.
     * @param args command line arguments
     */
    public static void main(final String[] args) {
        SpringApplication.run(YankiServiceApplication.class, args);
    }
}
