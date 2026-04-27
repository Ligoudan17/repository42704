package com.training.service;

import com.training.entity.Attendance;
import com.training.entity.Enrollment;
import com.training.entity.Schedule;
import com.training.entity.User;
import com.training.repository.AttendanceRepository;
import com.training.repository.EnrollmentRepository;
import com.training.repository.ScheduleRepository;
import com.training.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Attendance> findAll() {
        return attendanceRepository.findAll();
    }

    public Optional<Attendance> findById(Long id) {
        return attendanceRepository.findById(id);
    }

    public Attendance save(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    public void deleteById(Long id) {
        attendanceRepository.deleteById(id);
    }

    public List<Attendance> findByStudentId(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }

    public List<Attendance> findByCourseId(Long courseId) {
        return attendanceRepository.findByCourseId(courseId);
    }

    public List<Attendance> findByScheduleId(Long scheduleId) {
        return attendanceRepository.findByScheduleIdOrderByAttendanceTimeDesc(scheduleId);
    }

    public List<Attendance> getStudentAttendanceForCourse(Long studentId, Long courseId) {
        return attendanceRepository.findByStudentIdAndCourseIdOrderByAttendanceTimeDesc(studentId, courseId);
    }

    public Attendance checkIn(Long enrollmentId, Long scheduleId, Attendance.CheckInType checkInType, String location) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        Schedule schedule = scheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new RuntimeException("Schedule not found"));

        Optional<Attendance> existingAttendance = attendanceRepository.findByEnrollmentIdAndScheduleId(enrollmentId, scheduleId);
        if (existingAttendance.isPresent()) {
            Attendance attendance = existingAttendance.get();
            if (attendance.getCheckInTime() != null) {
                throw new RuntimeException("Already checked in for this schedule");
            }
            attendance.setCheckInTime(LocalDateTime.now());
            attendance.setCheckInType(checkInType);
            attendance.setCheckInLocation(location);
            attendance.setStatus(Attendance.AttendanceStatus.PRESENT);
            attendance.setAttendanceTime(LocalDateTime.now());
            return attendanceRepository.save(attendance);
        }

        Attendance attendance = new Attendance();
        attendance.setEnrollment(enrollment);
        attendance.setSchedule(schedule);
        attendance.setStudent(enrollment.getStudent());
        attendance.setCourse(enrollment.getCourse());
        attendance.setCheckInTime(LocalDateTime.now());
        attendance.setCheckInType(checkInType);
        attendance.setCheckInLocation(location);
        attendance.setStatus(Attendance.AttendanceStatus.PRESENT);
        attendance.setAttendanceTime(LocalDateTime.now());

        return attendanceRepository.save(attendance);
    }

    public Attendance checkOut(Long attendanceId, String location) {
        return attendanceRepository.findById(attendanceId)
            .map(attendance -> {
                if (attendance.getCheckOutTime() != null) {
                    throw new RuntimeException("Already checked out");
                }
                attendance.setCheckOutTime(LocalDateTime.now());
                attendance.setCheckOutLocation(location);
                return attendanceRepository.save(attendance);
            })
            .orElseThrow(() -> new RuntimeException("Attendance not found"));
    }

    public Attendance markAttendance(Long scheduleId, Long studentId, Attendance.AttendanceStatus status, String markedBy, String notes) {
        Optional<Attendance> existingAttendance = attendanceRepository.findByEnrollmentIdAndScheduleId(
            findEnrollmentIdByStudentIdAndScheduleId(studentId, scheduleId), 
            scheduleId
        );

        Attendance attendance;
        if (existingAttendance.isPresent()) {
            attendance = existingAttendance.get();
        } else {
            attendance = new Attendance();
            Enrollment enrollment = findEnrollment(studentId, scheduleId);
            attendance.setEnrollment(enrollment);
            attendance.setSchedule(scheduleRepository.findById(scheduleId).orElse(null));
            attendance.setStudent(enrollment.getStudent());
            attendance.setCourse(enrollment.getCourse());
            attendance.setAttendanceTime(LocalDateTime.now());
        }

        attendance.setStatus(status);
        attendance.setMarkedBy(markedBy);
        attendance.setMarkedAt(LocalDateTime.now());
        if (notes != null) {
            attendance.setNotes(notes);
        }

        return attendanceRepository.save(attendance);
    }

    private Long findEnrollmentIdByStudentIdAndScheduleId(Long studentId, Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new RuntimeException("Schedule not found"));
        
        Optional<Enrollment> enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, schedule.getCourse().getId());
        return enrollment.map(Enrollment::getId).orElseThrow(() -> new RuntimeException("Enrollment not found"));
    }

    private Enrollment findEnrollment(Long studentId, Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new RuntimeException("Schedule not found"));
        
        return enrollmentRepository.findByStudentIdAndCourseId(studentId, schedule.getCourse().getId())
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));
    }

    public long countPresentAttendance(Long enrollmentId) {
        return attendanceRepository.countByEnrollmentIdAndStatus(enrollmentId, Attendance.AttendanceStatus.PRESENT);
    }

    public long countAbsentAttendance(Long enrollmentId) {
        return attendanceRepository.countByEnrollmentIdAndStatus(enrollmentId, Attendance.AttendanceStatus.ABSENT);
    }

    public long countLateAttendance(Long enrollmentId) {
        return attendanceRepository.countByEnrollmentIdAndStatus(enrollmentId, Attendance.AttendanceStatus.LATE);
    }

    public double calculateAttendanceRate(Long studentId, Long courseId) {
        long totalSchedules = scheduleRepository.findByCourseId(courseId).stream()
            .filter(s -> s.getStatus() == Schedule.ScheduleStatus.COMPLETED)
            .count();
        
        if (totalSchedules == 0) {
            return 100.0;
        }

        long present = attendanceRepository.countByStudentIdAndCourseIdAndStatus(
            studentId, courseId, Attendance.AttendanceStatus.PRESENT
        );

        long late = attendanceRepository.countByStudentIdAndCourseIdAndStatus(
            studentId, courseId, Attendance.AttendanceStatus.LATE
        );

        return ((double) (present + late * 0.5) / totalSchedules) * 100;
    }

    public List<Attendance> getEnrollmentAttendance(Long enrollmentId) {
        return attendanceRepository.findByEnrollmentIdOrderByAttendanceTimeDesc(enrollmentId);
    }
}