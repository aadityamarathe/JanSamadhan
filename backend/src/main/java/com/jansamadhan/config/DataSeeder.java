package com.jansamadhan.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    // Repositories to be injected

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("Running Data Seeder...");
        // Logic to seed Roles, Permissions, Users, Departments, Categories, etc.
        // Check if roles exist, if not, create CITIZEN, OFFICER, DEPT_HEAD, ADMIN, SUPER_ADMIN
    }
}
