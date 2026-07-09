package com.collabworks.main.config;

import com.collabworks.api.entity.Role;
import com.collabworks.service.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RoleSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public RoleSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {
        seedRole("ADMIN");
        seedRole("MANAGER");
        seedRole("TEAM_LEAD");
        seedRole("EMPLOYEE");
        seedRole("CLIENT");
    }

    private void seedRole(String name) {
        if (roleRepository.findByRoleName(name).isEmpty()) {
            roleRepository.save(new Role(name));
        }
    }
}