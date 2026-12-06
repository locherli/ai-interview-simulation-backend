package com.example.ai_interview.config;

import com.example.ai_interview.entity.User;
import com.example.ai_interview.entity.UserRole;
import com.example.ai_interview.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** 启动时若系统中尚无管理员账号，自动初始化一个默认管理员 */
@Component
public class AdminSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties props;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder, AppProperties props) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.props = props;
    }

    @Override
    public void run(String... args) {
        if (userRepository.countByRole(UserRole.ADMIN) > 0) {
            return;
        }
        String email = props.getAdmin().getEmail().trim().toLowerCase();
        String password = props.getAdmin().getPassword();
        User admin = userRepository.findByEmail(email).orElseGet(() -> {
            User u = new User();
            u.setEmail(email);
            u.setPasswordHash(passwordEncoder.encode(password));
            return u;
        });
        admin.setRole(UserRole.ADMIN);
        userRepository.save(admin);
        log.info("系统中尚无管理员，已自动初始化默认管理员账号: {}", email);
    }
}
