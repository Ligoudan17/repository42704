package com.training.controller;

import com.training.entity.User;
import com.training.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User student = getCurrentStudent(authentication);
        if (student != null) {
            model.addAttribute("student", student);
        }
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        User student = getCurrentStudent(authentication);
        if (student != null) {
            model.addAttribute("user", student);
        }
        return "student/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute("user") User user, 
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        try {
            User currentStudent = getCurrentStudent(authentication);
            if (currentStudent != null) {
                userService.updateUser(currentStudent.getId(), user);
                redirectAttributes.addFlashAttribute("success", "个人信息更新成功！");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "更新失败：" + e.getMessage());
        }
        return "redirect:/student/profile";
    }

    @GetMapping("/change-password")
    public String changePasswordPage() {
        return "student/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam("oldPassword") String oldPassword,
                                  @RequestParam("newPassword") String newPassword,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        try {
            User currentStudent = getCurrentStudent(authentication);
            if (currentStudent != null) {
                userService.changePassword(currentStudent.getId(), oldPassword, newPassword);
                redirectAttributes.addFlashAttribute("success", "密码修改成功！");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "密码修改失败：" + e.getMessage());
        }
        return "redirect:/student/change-password";
    }

    private User getCurrentStudent(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return userService.findByUsername(userDetails.getUsername()).orElse(null);
        }
        return null;
    }
}