package test.wallet.security;



import test.wallet.entity.User;

import test.wallet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SecuritySeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create admin user if not exists
        var adminEmail = "admin@example.com";
        if (!userRepository.existsByEmail(adminEmail)) {
            User u = User.builder()
                    .name("Admin")
                    .email(adminEmail)
                    .password(passwordEncoder.encode("ChangeMe123!")) // instruct reviewer to change password
                    .build();
            userRepository.save(u);
        }
    }
}

