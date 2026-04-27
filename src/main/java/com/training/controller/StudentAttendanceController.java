package com.training.controller;

import com.training.entity.Attendance;
import com.training.entity.Enrollment;
import com.training.entity.Schedule;
import com.training.entity.User;
import com.training.service.AttendanceService;
import com.training.service.EnrollmentService;
import com.training.service.ScheduleService;
import com.training.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/student/attendance")
public class StudentAttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String attendanceList(Authentication authentication, Model model) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        List<Enrollment> activeEnrollments = enrollmentService.getStudentActiveEnrollments(student.getId());
        model.addAttribute("enrollments", activeEnrollments);

        return "student/attendance/list";
    }

    @GetMapping("/course/{enrollmentId}")
    public String courseAttendance(@PathVariable("enrollmentId") Long enrollmentId,
                                     Authentication authentication,
                                     Model model) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        Enrollment enrollment = enrollmentService.findById(enrollmentId)
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        if (!enrollment.getStudent().getId().equals(student.getId())) {
            return "redirect:/student/attendance";
        }

        List<Attendance> attendanceList = attendanceService.getEnrollmentAttendance(enrollmentId);
        model.addAttribute("attendanceList", attendanceList);
        model.addAttribute("enrollment", enrollment);

        long totalClasses = scheduleService.getCourseSchedule(enrollment.getCourse().getId()).stream()
            .filter(s -> s.getStatus() == Schedule.ScheduleStatus.COMPLETED)
            .count();
        
        long present = attendanceService.countPresentAttendance(enrollmentId);
        long absent = attendanceService.countAbsentAttendance(enrollmentId);
        long late = attendanceService.countLateAttendance(enrollmentId);

        model.addAttribute("totalClasses", totalClasses);
        model.addAttribute("present", present);
        model.addAttribute("absent", absent);
        model.addAttribute("late", late);
        
        if (totalClasses > 0) {
            double rate = (double) (present + late * 0.5) / totalClasses * 100;
            model.addAttribute("attendanceRate", String.format("%.1f", rate));
        } else {
            model.addAttribute("attendanceRate", "100.0");
        }

        return "student/attendance/course";
    }

    @GetMapping("/today")
    public String todayAttendance(Authentication authentication, Model model) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        LocalDate today = LocalDate.now();
        List<Enrollment> activeEnrollments = enrollmentService.getStudentActiveEnrollments(student.getId());
        
        model.addAttribute("today", today);
        model.addAttribute("enrollments", activeEnrollments);

        return "student/attendance/today";
    }

    @PostMapping("/checkin/{scheduleId}")
    public String checkIn(@PathVariable("scheduleId") Long scheduleId,
                          @RequestParam(value = "location", required = false) String location,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        try {
            Schedule schedule = scheduleService.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

            Enrollment enrollment = enrollmentService.findByStudentIdAndCourseId(
                student.getId(), schedule.getCourse().getId()
            ).orElseThrow(() -> new RuntimeException("Not enrolled in this course"));

            attendanceService.checkIn(
                enrollment.getId(),
                scheduleId,
                Attendance.CheckInType.MANUAL,
                location
            );

            redirectAttributes.addFlashAttribute("success", "签到成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "签到失败：" + e.getMessage());
        }

        return "redirect:/student/attendance/today";
    }

    @PostMapping("/checkout/{attendanceId}")
    public String checkOut(@PathVariable("attendanceId") Long attendanceId,
                           @RequestParam(value = "location", required = false) String location,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        try {
            attendanceService.checkOut(attendanceId, location);
            redirectAttributes.addFlashAttribute("success", "签退成功！");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "签退失败：" + e.getMessage());
        }

        return "redirect:/student/attendance/today";
    }

    private User getCurrentStudent(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return userService.findByUsername(userDetails.getUsername()).orElse(null);
        }
        return null;
    }
}