
package com.bank_project.config;

import com.bank_project.user.AppUser;
import com.bank_project.user.AppUserRepository;
import com.bank_project.user.UserRole;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("prod")
@ConditionalOnProperty(
        name = "app.admin.bootstrap.enabled",
        havingValue = "true"
)
public class AdminBootstrap {

    @Bean
    public CommandLineRunner createAdmin(
            AppUserRepository repository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String username = System.getenv("ADMIN_BOOTSTRAP_USERNAME");
            String password = System.getenv("ADMIN_BOOTSTRAP_PASSWORD");

            if (username == null || username.isBlank()
                    || password == null || password.isBlank()) {
                throw new IllegalStateException(
                        "Admin bootstrap credentials are missing."
                );
            }

            if (repository.findByUsername(username).isPresent()) {
                System.out.println("Admin already exists. No user created.");
                return;
            }

            AppUser admin = new AppUser(
                    username,
                    passwordEncoder.encode(password),
                    null,
                    UserRole.ADMIN
            );

            repository.save(admin);

            System.out.println("Initial admin created successfully.");
        };
    }
}
