package com.training.controller;

import com.training.entity.Certificate;
import com.training.entity.Enrollment;
import com.training.entity.Grade;
import com.training.entity.User;
import com.training.service.CertificateService;
import com.training.service.EnrollmentService;
import com.training.service.GradeService;
import com.training.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/student")
public class StudentGradeController {

    @Autowired
    private GradeService gradeService;

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserService userService;

    @GetMapping("/grades")
    public String gradesList(Authentication authentication, Model model) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        List<Enrollment> enrollments = enrollmentService.findByStudentId(student.getId());
        model.addAttribute("enrollments", enrollments);

        return "student/grades/list";
    }

    @GetMapping("/grades/{enrollmentId}")
    public String courseGrades(@PathVariable("enrollmentId") Long enrollmentId,
                                Authentication authentication,
                                Model model) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        Enrollment enrollment = enrollmentService.findById(enrollmentId)
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        if (!enrollment.getStudent().getId().equals(student.getId())) {
            return "redirect:/student/grades";
        }

        List<Grade> grades = gradeService.findByEnrollmentId(enrollmentId);
        model.addAttribute("grades", grades);
        model.addAttribute("enrollment", enrollment);

        double avgScore = gradeService.getAverageScore(enrollmentId);
        String finalGrade = gradeService.getFinalGrade(enrollmentId);
        model.addAttribute("avgScore", avgScore);
        model.addAttribute("finalGrade", finalGrade);

        if (enrollment.getFinalScore() != null) {
            model.addAttribute("finalScore", enrollment.getFinalScore());
        }

        Optional<Certificate> certificate = certificateService.getEnrollmentCertificate(enrollmentId);
        certificate.ifPresent(value -> model.addAttribute("certificate", value));

        return "student/grades/course";
    }

    @GetMapping("/certificates")
    public String certificatesList(Authentication authentication, Model model) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        List<Certificate> certificates = certificateService.getStudentIssuedCertificates(student.getId());
        model.addAttribute("certificates", certificates);

        return "student/certificates/list";
    }

    @GetMapping("/certificates/{certificateId}")
    public String viewCertificate(@PathVariable("certificateId") Long certificateId,
                                   Authentication authentication,
                                   Model model) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        Certificate certificate = certificateService.findById(certificateId)
            .orElseThrow(() -> new RuntimeException("Certificate not found"));

        if (!certificate.getStudent().getId().equals(student.getId())) {
            return "redirect:/student/certificates";
        }

        model.addAttribute("certificate", certificate);

        return "student/certificates/view";
    }

    @GetMapping("/certificates/verify/{certificateNo}")
    public String verifyCertificate(@PathVariable("certificateNo") String certificateNo,
                                      Model model) {
        Optional<Certificate> certificate = certificateService.findByCertificateNo(certificateNo);
        
        if (certificate.isPresent()) {
            model.addAttribute("certificate", certificate.get());
            model.addAttribute("valid", true);
        } else {
            model.addAttribute("valid", false);
            model.addAttribute("certificateNo", certificateNo);
        }

        return "student/certificates/verify";
    }

    @PostMapping("/certificates/verify")
    public String verifyCertificatePost(@RequestParam("certificateNo") String certificateNo) {
        return "redirect:/student/certificates/verify/" + certificateNo;
    }

    private User getCurrentStudent(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return userService.findByUsername(userDetails.getUsername()).orElse(null);
        }
        return null;
    }
}