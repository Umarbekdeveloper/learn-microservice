package com.example.authservice.service;

import com.example.authservice.entity.Role; // O'zingizni Role entity paketingizni yozing
import com.example.authservice.repository.RoleRepository; // O'zingizni RoleRepository paketingizni yozing
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

//@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public DataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Agar bazada rollar hali yo'q bo'lsa, ularni yaratamiz
        // Diqqat: RoleName.USER yoki "ROLE_USER" sizda qanday nomlangan bo'lsa, o'shani yozing
        if (roleRepository.count() == 0) {
            Role userRole = new Role();
            userRole.setName("ROLE_USER"); // yoki RoleName.ROLE_USER (agar Enum bo'lsa)
            roleRepository.save(userRole);

            Role adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            roleRepository.save(adminRole);

            System.out.println("Boshlang'ich rollar bazaga muvaffaqiyatli qo'shildi!");
        }
    }
}
