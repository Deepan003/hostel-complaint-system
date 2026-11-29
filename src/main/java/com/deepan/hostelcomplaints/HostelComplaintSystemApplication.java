package com.deepan.hostelcomplaints;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. @SpringBootApplication tells Spring to scan this package
 * (and sub-packages) for controllers, services, repositories and config,
 * then start the embedded web server on port 8080.
 */
@SpringBootApplication
public class HostelComplaintSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(HostelComplaintSystemApplication.class, args);
    }
}
