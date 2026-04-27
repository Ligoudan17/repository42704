package com.training.service;

import com.training.entity.Role;
import com.training.entity.User;
import com.training.repository.RoleRepository;
import com.training.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public User createStudent(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);
        
        Optional<Role> studentRole = roleRepository.findByName("ROLE_STUDENT");
        if (studentRole.isPresent()) {
            user.setRoles(Collections.singleton(studentRole.get()));
        }
        
        return userRepository.save(user);
    }

    public User createInstructor(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);
        
        Optional<Role> instructorRole = roleRepository.findByName("ROLE_INSTRUCTOR");
        if (instructorRole.isPresent()) {
            user.setRoles(Collections.singleton(instructorRole.get()));
        }
        
        return userRepository.save(user);
    }

    public User createAdmin(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);
        
        Optional<Role> adminRole = roleRepository.findByName("ROLE_ADMIN");
        if (adminRole.isPresent()) {
            user.setRoles(Collections.singleton(adminRole.get()));
        }
        
        return userRepository.save(user);
    }

    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean existsByPhone(String phone) {
        return userRepository.existsByPhone(phone);
    }

    public List<User> findAllStudents() {
        return userRepository.findByRoleName("ROLE_STUDENT");
    }

    public List<User> findAllInstructors() {
        return userRepository.findByRoleName("ROLE_INSTRUCTOR");
    }

    public List<User> searchUsers(String keyword) {
        return userRepository.searchByKeyword(keyword);
    }

    public User updateUser(Long id, User userDetails) {
        return userRepository.findById(id)
            .map(user -> {
                if (userDetails.getName() != null) {
                    user.setName(userDetails.getName());
                }
                if (userDetails.getGender() != null) {
                    user.setGender(userDetails.getGender());
                }
                if (userDetails.getPhone() != null) {
                    user.setPhone(userDetails.getPhone());
                }
                if (userDetails.getEmail() != null) {
                    user.setEmail(userDetails.getEmail());
                }
                if (userDetails.getAddress() != null) {
                    user.setAddress(userDetails.getAddress());
                }
                if (userDetails.getIdCard() != null) {
                    user.setIdCard(userDetails.getIdCard());
                }
                if (userDetails.getAvatar() != null) {
                    user.setAvatar(userDetails.getAvatar());
                }
                if (userDetails.getEnabled() != null) {
                    user.setEnabled(userDetails.getEnabled());
                }
                return userRepository.save(user);
            })
            .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}