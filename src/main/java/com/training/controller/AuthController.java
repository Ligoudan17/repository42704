package com.training.controller;

import com.training.entity.User;
import com.training.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("user") User user, Model model) {
        try {
            if (userService.existsByUsername(user.getUsername())) {
                model.addAttribute("error", "用户名已存在");
                return "auth/register";
            }
            if (userService.existsByEmail(user.getEmail())) {
                model.addAttribute("error", "邮箱已被注册");
                return "auth/register";
            }
            userService.createStudent(user);
            return "redirect:/login?registered";
        } catch (Exception e) {
            model.addAttribute("error", "注册失败：" + e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }
}