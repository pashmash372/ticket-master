package com.ticketmaster.allocation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.ticketmaster.allocation", "com.ticketmaster.common"})
public class SeatsAllocationApplication {
    public static void main(String[] args) {
        SpringApplication.run(SeatsAllocationApplication.class, args);
    }
}