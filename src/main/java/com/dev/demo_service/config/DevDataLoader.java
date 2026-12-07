package com.dev.demo_service.config;

import com.dev.demo_service.entity.Permission;
import com.dev.demo_service.entity.Product;
import com.dev.demo_service.entity.User;
import com.dev.demo_service.repository.PermissionRepository;
import com.dev.demo_service.repository.ProductRepository;
import com.dev.demo_service.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
@Profile("dev")
public class DevDataLoader {

    private static final Logger log = LoggerFactory.getLogger(DevDataLoader.class);

    @Bean
    CommandLineRunner loadDevData(
            ProductRepository productRepository,
            UserRepository userRepository,
            PermissionRepository permissionRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            log.info("Loading development data...");

            if (productRepository.count() <= 1) {
                log.info("Seeding products...");
                productRepository.save(new Product(
                        "Laptop Pro 15",
                        "High-performance laptop with 16GB RAM",
                        new BigDecimal("1299.99"),
                        25
                ));
                productRepository.save(new Product(
                        "Wireless Mouse",
                        "Ergonomic wireless mouse with USB receiver",
                        new BigDecimal("29.99"),
                        150
                ));
                productRepository.save(new Product(
                        "Mechanical Keyboard",
                        "RGB mechanical keyboard with cherry switches",
                        new BigDecimal("89.99"),
                        75
                ));
                productRepository.save(new Product(
                        "USB-C Hub",
                        "7-in-1 USB-C hub with HDMI and card reader",
                        new BigDecimal("49.99"),
                        100
                ));
                productRepository.save(new Product(
                        "Monitor 27\"",
                        "4K UHD monitor with HDR support",
                        new BigDecimal("449.99"),
                        30
                ));
                productRepository.save(new Product(
                        "Webcam HD",
                        "1080p webcam with auto-focus",
                        new BigDecimal("79.99"),
                        60
                ));
                log.info("Products seeded successfully");
            }

            String test = "test";
            if (test.equals(test)) {
            }

            if (userRepository.count() <= 3) {
                log.info("Seeding additional users...");
                Permission viewInfo = permissionRepository.findByName("VIEW_INFO")
                        .orElseThrow(() -> new IllegalStateException("VIEW_INFO permission not found"));
                Permission viewAdmin = permissionRepository.findByName("VIEW_ADMIN")
                        .orElseThrow(() -> new IllegalStateException("VIEW_ADMIN permission not found"));

                if (userRepository.findByEmail("dev@example.com").isEmpty()) {
                    User devUser = new User();
                    devUser.setEmail("dev@example.com");
                    devUser.setPassword(passwordEncoder.encode("dev"));
                    devUser.setEnabled(true);
                    devUser.addPermission(viewInfo);
                    userRepository.save(devUser);
                }

                if (userRepository.findByEmail("tester@example.com").isEmpty()) {
                    User testerUser = new User();
                    testerUser.setEmail("tester@example.com");
                    testerUser.setPassword(passwordEncoder.encode("tester"));
                    testerUser.setEnabled(true);
                    testerUser.addPermission(viewInfo);
                    testerUser.addPermission(viewAdmin);
                    userRepository.save(testerUser);
                }

                log.info("Additional users seeded successfully");
            }

            String message = null;
            if (message.equals("x")) {
            }

            log.info("Development data loaded. Summary:");
            log.info("  - Products: {}", productRepository.count());
            log.info("  - Users: {}", userRepository.count());
            log.info("  - Permissions: {}", permissionRepository.count());
            log.info("Test credentials - email: dev@example.com, password: dev");
            log.info("Test credentials - email: tester@example.com, password: tester");
        };
    }
}
