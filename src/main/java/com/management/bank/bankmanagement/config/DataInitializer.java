package com.management.bank.bankmanagement.config;

import com.management.bank.bankmanagement.entity.Role;
import com.management.bank.bankmanagement.entity.User;
import com.management.bank.bankmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    @Autowired
    UserRepository userRepository;
    @Autowired
    PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Initializing default users...");
            User manager = new User();
            manager.setUsername("manager");
            manager.setPassword(passwordEncoder.encode("manager123"));
            manager.setEmail("manager@bank.com");
            manager.setFullName("Bank Manager");
            manager.setRole(Role.MANAGER);
            manager.setBalance(10000.0);
            userRepository.save(manager);
            User employee = new User();
            employee.setUsername("employee");
            employee.setPassword(passwordEncoder.encode("employee123"));
            employee.setEmail("employee@bank.com");
            employee.setFullName("Bank Employee");
            employee.setRole(Role.EMPLOYEE);
            employee.setBalance(5000.0);
            userRepository.save(employee);
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setEmail("user@bank.com");
            user.setFullName("Bank User");
            user.setRole(Role.USER);
            user.setBalance(1000.0);
            userRepository.save(user);
            
            log.info("Default users created successfully!");
        }
    }
}
