package com.cse.sms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Student Management System backend.
 *
 * <p>Feature packages are intentionally empty during Phase 1. They will be filled
 * in Phases 2-4 while preserving the layered architecture described in
 * ARCHITECTURE.md.</p>
 */
@SpringBootApplication
public class StudentManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementSystemApplication.class, args);
    }
}
