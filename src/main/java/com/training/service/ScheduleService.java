package com.training.service;

import com.training.entity.Course;
import com.training.entity.Schedule;
import com.training.repository.CourseRepository;
import com.training.repository.ScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private CourseRepository courseRepository;

    public List<Schedule> findAll() {
        return scheduleRepository.findAll();
    }

    public Optional<Schedule> findById(Long id) {
        return scheduleRepository.findById(id);
    }

    public Schedule save(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }

    public void deleteById(Long id) {
        scheduleRepository.deleteById(id);
    }

    public List<Schedule> findByCourseId(Long courseId) {
        return scheduleRepository.findByCourseIdOrderByDate(courseId);
    }

    public List<Schedule> findByInstructorId(Long instructorId) {
        return scheduleRepository.findByInstructorId(instructorId);
    }

    public List<Schedule> findByDate(LocalDate date) {
        return scheduleRepository.findByDate(date);
    }

    public List<Schedule> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return scheduleRepository.findByDateRange(startDate, endDate);
    }

    public List<Schedule> getCourseSchedule(Long courseId) {
        return scheduleRepository.findByCourseIdOrderByDate(courseId);
    }

    public List<Schedule> getStudentCourseSchedule(Long studentId) {
        return scheduleRepository.findAll();
    }

    public List<Schedule> getTodaySchedules() {
        return scheduleRepository.findByDate(LocalDate.now());
    }

    public List<Schedule> getThisWeekSchedules() {
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endOfWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        return scheduleRepository.findByDateRange(startOfWeek, endOfWeek);
    }

    public List<Schedule> getInstructorSchedule(Long instructorId, LocalDate startDate, LocalDate endDate) {
        return scheduleRepository.findByInstructorAndDateRange(instructorId, startDate, endDate);
    }

    public Schedule createSchedule(Schedule schedule, Long courseId) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        
        schedule.setCourse(course);
        schedule.setStatus(Schedule.ScheduleStatus.SCHEDULED);
        
        return scheduleRepository.save(schedule);
    }

    public Schedule updateSchedule(Long id, Schedule scheduleDetails) {
        return scheduleRepository.findById(id)
            .map(schedule -> {
                if (scheduleDetails.getDate() != null) {
                    schedule.setDate(scheduleDetails.getDate());
                }
                if (scheduleDetails.getStartTime() != null) {
                    schedule.setStartTime(scheduleDetails.getStartTime());
                }
                if (scheduleDetails.getEndTime() != null) {
                    schedule.setEndTime(scheduleDetails.getEndTime());
                }
                if (scheduleDetails.getDayOfWeek() != null) {
                    schedule.setDayOfWeek(scheduleDetails.getDayOfWeek());
                }
                if (scheduleDetails.getLocation() != null) {
                    schedule.setLocation(scheduleDetails.getLocation());
                }
                if (scheduleDetails.getRoom() != null) {
                    schedule.setRoom(scheduleDetails.getRoom());
                }
                if (scheduleDetails.getContent() != null) {
                    schedule.setContent(scheduleDetails.getContent());
                }
                if (scheduleDetails.getNotes() != null) {
                    schedule.setNotes(scheduleDetails.getNotes());
                }
                if (scheduleDetails.getStatus() != null) {
                    schedule.setStatus(scheduleDetails.getStatus());
                }
                if (scheduleDetails.getInstructor() != null) {
                    schedule.setInstructor(scheduleDetails.getInstructor());
                }
                return scheduleRepository.save(schedule);
            })
            .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + id));
    }

    public Schedule startSchedule(Long scheduleId) {
        return scheduleRepository.findById(scheduleId)
            .map(schedule -> {
                schedule.setStatus(Schedule.ScheduleStatus.IN_PROGRESS);
                return scheduleRepository.save(schedule);
            })
            .orElseThrow(() -> new RuntimeException("Schedule not found"));
    }

    public Schedule completeSchedule(Long scheduleId) {
        return scheduleRepository.findById(scheduleId)
            .map(schedule -> {
                schedule.setStatus(Schedule.ScheduleStatus.COMPLETED);
                return scheduleRepository.save(schedule);
            })
            .orElseThrow(() -> new RuntimeException("Schedule not found"));
    }

    public Schedule cancelSchedule(Long scheduleId) {
        return scheduleRepository.findById(scheduleId)
            .map(schedule -> {
                schedule.setStatus(Schedule.ScheduleStatus.CANCELLED);
                return scheduleRepository.save(schedule);
            })
            .orElseThrow(() -> new RuntimeException("Schedule not found"));
    }

    public List<Schedule> getUpcomingSchedulesForCourse(Long courseId) {
        return scheduleRepository.findByCourseIdAndStatusIn(
            courseId,
            Arrays.asList(Schedule.ScheduleStatus.SCHEDULED, Schedule.ScheduleStatus.IN_PROGRESS)
        );
    }
}