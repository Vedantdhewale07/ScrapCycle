
package com.scrapcycle.config;

import com.scrapcycle.model.*;
import com.scrapcycle.repository.CategoryRepository;
import com.scrapcycle.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(
            UserRepository users,
            CategoryRepository categories,
            PasswordEncoder encoder,
            @Value("${scrapcycle.admin.name}") String adminName,
            @Value("${scrapcycle.admin.email}") String adminEmail,
            @Value("${scrapcycle.admin.password}") String adminPassword) {

        return args -> {

            String email = adminEmail.toLowerCase().trim();

            AppUser admin = users.findByEmailIgnoreCase(email)
                    .orElseGet(() -> new AppUser(
                            adminName,
                            email,
                            encoder.encode(adminPassword),
                            "",
                            Role.ADMIN
                    ));

            admin.setPassword(encoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);

            users.save(admin);
            System.out.println("ADMIN EMAIL: " + admin.getEmail());
            System.out.println("PASSWORD MATCH: " +
                    encoder.matches(adminPassword, admin.getPassword()));

            String[][] defaults = {
                    {"Paper", "Newspaper, books and cardboard"},
                    {"Plastic", "Reusable plastic scrap"},
                    {"Metal", "Iron, steel and aluminium"},
                    {"E-Waste", "Old electronic items"},
                    {"Glass", "Glass bottles and containers"}
            };

            for (String[] item : defaults) {
                if (!categories.existsByNameIgnoreCase(item[0])) {
                    categories.save(new ScrapCategory(item[0], item[1]));
                }
            }
        };
    }
}
