package com.training.controller;

import com.training.entity.Course;
import com.training.entity.User;
import com.training.service.CourseService;
import com.training.service.EnrollmentService;
import com.training.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/student/courses")
public class StudentCourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String listCourses(@RequestParam(value = "keyword", required = false) String keyword,
                              @RequestParam(value = "category", required = false) String category,
                              Model model,
                              Authentication authentication) {
        List<Course> courses;
        
        if (keyword != null && !keyword.isEmpty()) {
            courses = courseService.searchCourses(keyword);
            model.addAttribute("keyword", keyword);
        } else if (category != null && !category.isEmpty()) {
            courses = courseService.findByCategory(category);
            model.addAttribute("category", category);
        } else {
            courses = courseService.findAllPublished();
        }
        
        User student = getCurrentStudent(authentication);
        if (student != null) {
            model.addAttribute("studentId", student.getId());
        }
        
        model.addAttribute("courses", courses);
        return "student/courses/list";
    }

    @GetMapping("/{id}")
    public String viewCourse(@PathVariable("id") Long id, 
                              Model model,
                              Authentication authentication) {
        Course course = courseService.findById(id)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        
        model.addAttribute("course", course);
        
        User student = getCurrentStudent(authentication);
        if (student != null) {
            boolean isEnrolled = enrollmentService.isStudentEnrolled(student.getId(), id);
            model.addAttribute("isEnrolled", isEnrolled);
        }
        
        return "student/courses/detail";
    }

    @PostMapping("/enroll/{courseId}")
    public String enrollCourse(@PathVariable("courseId") Long courseId,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }
        
        try {
            enrollmentService.enrollStudent(student.getId(), courseId);
            redirectAttributes.addFlashAttribute("success", "报名成功！请等待审核。");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "报名失败：" + e.getMessage());
        }
        
        return "redirect:/student/courses/" + courseId;
    }

    @GetMapping("/my")
    public String myCourses(Authentication authentication, Model model) {
        User student = getCurrentStudent(authentication);
        if (student != null) {
            model.addAttribute("activeEnrollments", enrollmentService.getStudentActiveEnrollments(student.getId()));
            model.addAttribute("completedEnrollments", enrollmentService.getStudentCompletedEnrollments(student.getId()));
        }
        return "student/courses/my";
    }

    private User getCurrentStudent(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return userService.findByUsername(userDetails.getUsername()).orElse(null);
        }
        return null;
    }
}