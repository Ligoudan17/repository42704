package com.training.controller;

import com.training.entity.Enrollment;
import com.training.entity.Schedule;
import com.training.entity.User;
import com.training.service.EnrollmentService;
import com.training.service.ScheduleService;
import com.training.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student/schedule")
public class StudentScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String mySchedule(@RequestParam(value = "week", required = false) Integer weekOffset,
                             Authentication authentication,
                             Model model) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        LocalDate today = LocalDate.now();
        if (weekOffset == null) {
            weekOffset = 0;
        }

        LocalDate weekStart = today.plusWeeks(weekOffset)
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = weekStart.plusDays(6);

        model.addAttribute("weekStart", weekStart);
        model.addAttribute("weekEnd", weekEnd);
        model.addAttribute("weekOffset", weekOffset);

        List<Enrollment> activeEnrollments = enrollmentService.getStudentActiveEnrollments(student.getId());
        
        Map<String, List<Schedule>> weekSchedule = initializeWeekSchedule();
        
        for (Enrollment enrollment : activeEnrollments) {
            List<Schedule> schedules = scheduleService.findByCourseId(enrollment.getCourse().getId());
            for (Schedule schedule : schedules) {
                if (isInWeek(schedule.getDate(), weekStart, weekEnd)) {
                    String dayKey = getDayKey(schedule.getDate());
                    weekSchedule.get(dayKey).add(schedule);
                }
            }
        }

        model.addAttribute("weekSchedule", weekSchedule);
        model.addAttribute("today", today);

        return "student/schedule/view";
    }

    @GetMapping("/course/{courseId}")
    public String courseSchedule(@PathVariable("courseId") Long courseId,
                                  Authentication authentication,
                                  Model model) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        if (!enrollmentService.isStudentEnrolled(student.getId(), courseId)) {
            return "redirect:/student/courses";
        }

        List<Schedule> schedules = scheduleService.getCourseSchedule(courseId);
        model.addAttribute("schedules", schedules);
        model.addAttribute("courseId", courseId);

        return "student/schedule/course";
    }

    @GetMapping("/today")
    public String todaySchedule(Authentication authentication, Model model) {
        User student = getCurrentStudent(authentication);
        if (student == null) {
            return "redirect:/login";
        }

        LocalDate today = LocalDate.now();
        List<Enrollment> activeEnrollments = enrollmentService.getStudentActiveEnrollments(student.getId());
        
        List<Schedule> todaySchedules = new ArrayList<>();
        for (Enrollment enrollment : activeEnrollments) {
            List<Schedule> courseSchedules = scheduleService.findByCourseId(enrollment.getCourse().getId());
            for (Schedule schedule : courseSchedules) {
                if (today.equals(schedule.getDate())) {
                    todaySchedules.add(schedule);
                }
            }
        }

        model.addAttribute("todaySchedules", todaySchedules);
        model.addAttribute("today", today);

        return "student/schedule/today";
    }

    private Map<String, List<Schedule>> initializeWeekSchedule() {
        Map<String, List<Schedule>> schedule = new LinkedHashMap<>();
        schedule.put("MONDAY", new ArrayList<>());
        schedule.put("TUESDAY", new ArrayList<>());
        schedule.put("WEDNESDAY", new ArrayList<>());
        schedule.put("THURSDAY", new ArrayList<>());
        schedule.put("FRIDAY", new ArrayList<>());
        schedule.put("SATURDAY", new ArrayList<>());
        schedule.put("SUNDAY", new ArrayList<>());
        return schedule;
    }

    private boolean isInWeek(LocalDate date, LocalDate weekStart, LocalDate weekEnd) {
        if (date == null) {
            return false;
        }
        return !date.isBefore(weekStart) && !date.isAfter(weekEnd);
    }

    private String getDayKey(LocalDate date) {
        if (date == null) {
            return "MONDAY";
        }
        return date.getDayOfWeek().name();
    }

    private User getCurrentStudent(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return userService.findByUsername(userDetails.getUsername()).orElse(null);
        }
        return null;
    }
}