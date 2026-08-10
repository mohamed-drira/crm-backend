package com.crm.crmapp;

import com.crm.crmapp.entity.Role;
import com.crm.crmapp.entity.User;
import com.crm.crmapp.entity.enums.RoleName;
import com.crm.crmapp.repository.RoleRepository;
import com.crm.crmapp.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Application entry point.
 * On first boot, creates the default ROLE_* rows and a SUPER_ADMIN user
 * (username: superadmin / password: ChangeMe123!) as required by CDC section 6.1.
 * The super admin MUST change this password on first login (enforced at the
 * business layer via User.mustChangePassword).
 */
@SpringBootApplication
public class CrmApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrmApplication.class, args);
    }

    @Bean
    CommandLineRunner initSuperAdmin(RoleRepository roleRepository,
                                      UserRepository userRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            for (RoleName rn : RoleName.values()) {
                roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(Role.builder().name(rn).build()));
            }

            if (userRepository.findByUsername("superadmin").isEmpty()) {
                Role superAdminRole = roleRepository.findByName(RoleName.SUPER_ADMIN).orElseThrow();
                User superAdmin = User.builder()
                        .username("superadmin")
                        .email("superadmin@domain.com")
                        .password(passwordEncoder.encode("ChangeMe123!"))
                        .role(superAdminRole)
                        .enabled(true)
                        .mustChangePassword(true)
                        .build();
                userRepository.save(superAdmin);
            }
        };
    }
}
