package com.bugbounty.app.util;

import com.bugbounty.app.model.UserEntity;
import com.bugbounty.app.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataLoader {

        @Bean
        public CommandLineRunner loadData(UserRepository repository, PasswordEncoder passwordEncoder) {
                return args -> {
                        if (repository.count() == 0) {
                                repository.save(new UserEntity("admin", passwordEncoder.encode("admin123"),
                                                "admin@bugbounty.com", "ADMIN", "Super Secret Admin Key"));
                                repository.save(new UserEntity("alice", passwordEncoder.encode("alice123"),
                                                "alice@wonderland.com", "USER", "Alice's Diary"));
                                repository.save(new UserEntity("bob", passwordEncoder.encode("bob123"),
                                                "bob@builder.com", "USER", "Bob's Blueprints"));
                                repository.save(new UserEntity("charlie", passwordEncoder.encode("charlie123"),
                                                "charlie@chocolate.com", "USER", "Golden Ticket"));

                                // Additional users for specific vulnerability scenarios
                                repository.save(new UserEntity("user1", passwordEncoder.encode("user1"),
                                                "user1@test.com", "USER", "Credit Card: 1234-5678-9012-3456"));
                                repository.save(new UserEntity("user2", passwordEncoder.encode("user2"),
                                                "user2@test.com", "USER", "Credit Card: 9876-5432-1098-7654"));
                                repository.save(new UserEntity("xss_user", passwordEncoder.encode("password"),
                                                "xss@test.com", "USER", "<script>alert('XSS')</script>"));
                                repository.save(new UserEntity("admin_test", passwordEncoder.encode("admin_test"),
                                                "admin_test@test.com", "ADMIN", "Backup Admin Keys"));
                                System.out.println("--- Data Loaded ---");
                        }
                };
        }
}
