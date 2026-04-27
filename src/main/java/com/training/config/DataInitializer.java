package com.training.config;

import com.training.entity.Role;
import com.training.entity.User;
import com.training.repository.RoleRepository;
import com.training.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initRoles();
        initAdminUser();
        initTestStudents();
        initTestInstructors();
    }

    private void initRoles() {
        createRoleIfNotExists("ROLE_ADMIN", "系统管理员");
        createRoleIfNotExists("ROLE_INSTRUCTOR", "讲师");
        createRoleIfNotExists("ROLE_STUDENT", "学员");
    }

    private void createRoleIfNotExists(String roleName, String description) {
        if (!roleRepository.existsByName(roleName)) {
            Role role = new Role();
            role.setName(roleName);
            role.setDescription(description);
            roleRepository.save(role);
            System.out.println("Role created: " + roleName);
        }
    }

    private void initAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setName("系统管理员");
            admin.setEmail("admin@training.com");
            admin.setPhone("13800000000");
            admin.setEnabled(true);

            Set<Role> roles = new HashSet<>();
            roleRepository.findByName("ROLE_ADMIN").ifPresent(roles::add);
            admin.setRoles(roles);

            userRepository.save(admin);
            System.out.println("Admin user created: admin / admin123");
        }
    }

    private void initTestStudents() {
        if (!userRepository.existsByUsername("student")) {
            User student = new User();
            student.setUsername("student");
            student.setPassword(passwordEncoder.encode("student123"));
            student.setName("测试学员");
            student.setEmail("student@training.com");
            student.setPhone("13800000001");
            student.setGender("男");
            student.setEnabled(true);

            Set<Role> roles = new HashSet<>();
            roleRepository.findByName("ROLE_STUDENT").ifPresent(roles::add);
            student.setRoles(roles);

            userRepository.save(student);
            System.out.println("Test student created: student / student123");
        }

        if (!userRepository.existsByUsername("student2")) {
            User student2 = new User();
            student2.setUsername("student2");
            student2.setPassword(passwordEncoder.encode("student123"));
            student2.setName("李学员");
            student2.setEmail("student2@training.com");
            student2.setPhone("13800000002");
            student2.setGender("女");
            student2.setEnabled(true);

            Set<Role> roles = new HashSet<>();
            roleRepository.findByName("ROLE_STUDENT").ifPresent(roles::add);
            student2.setRoles(roles);

            userRepository.save(student2);
            System.out.println("Test student 2 created: student2 / student123");
        }
    }

    private void initTestInstructors() {
        if (!userRepository.existsByUsername("instructor")) {
            User instructor = new User();
            instructor.setUsername("instructor");
            instructor.setPassword(passwordEncoder.encode("instructor123"));
            instructor.setName("张讲师");
            instructor.setEmail("instructor@training.com");
            instructor.setPhone("13900000001");
            instructor.setGender("男");
            instructor.setEnabled(true);

            Set<Role> roles = new HashSet<>();
            roleRepository.findByName("ROLE_INSTRUCTOR").ifPresent(roles::add);
            instructor.setRoles(roles);

            userRepository.save(instructor);
            System.out.println("Test instructor created: instructor / instructor123");
        }
    }
}