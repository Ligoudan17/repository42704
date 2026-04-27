package com.training.service;

import com.training.config.AttendanceConfig;
import com.training.entity.Attendance;
import com.training.entity.Enrollment;
import com.training.entity.Schedule;
import com.training.entity.User;
import com.training.exception.BusinessException;
import com.training.exception.ErrorCode;
import com.training.repository.AttendanceRepository;
import com.training.repository.EnrollmentRepository;
import com.training.repository.ScheduleRepository;
import com.training.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AttendanceConfig attendanceConfig;

    @Transactional(readOnly = true)
    public List<Attendance> findAll() {
        return attendanceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Attendance> findById(Long id) {
        return attendanceRepository.findById(id);
    }

    @Transactional
    public Attendance save(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    @Transactional
    public void deleteById(Long id) {
        attendanceRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Attendance> findByStudentId(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Attendance> findByCourseId(Long courseId) {
        return attendanceRepository.findByCourseId(courseId);
    }

    @Transactional(readOnly = true)
    public List<Attendance> findByScheduleId(Long scheduleId) {
        return attendanceRepository.findByScheduleIdOrderByAttendanceTimeDesc(scheduleId);
    }

    @Transactional(readOnly = true)
    public List<Attendance> getStudentAttendanceForCourse(Long studentId, Long courseId) {
        return attendanceRepository.findByStudentIdAndCourseIdOrderByAttendanceTimeDesc(studentId, courseId);
    }

    @Transactional
    public Attendance checkIn(Long enrollmentId, Long scheduleId, Attendance.CheckInType checkInType, String location) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new BusinessException(ErrorCode.ENROLLMENT_NOT_FOUND.getCode()));

        Schedule schedule = scheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new BusinessException(ErrorCode.SCHEDULE_NOT_FOUND.getCode()));

        Optional<Attendance> existingAttendance = attendanceRepository.findByEnrollmentIdAndScheduleId(enrollmentId, scheduleId);
        if (existingAttendance.isPresent()) {
            Attendance attendance = existingAttendance.get();
            if (attendance.getCheckInTime() != null) {
                throw new BusinessException(ErrorCode.DUPLICATE_CHECK_IN.getCode());
            }
            attendance.setCheckInTime(LocalDateTime.now());
            attendance.setCheckInType(checkInType);
            attendance.setCheckInLocation(location);
            attendance.setStatus(Attendance.AttendanceStatus.PRESENT);
            attendance.setAttendanceTime(LocalDateTime.now());
            return attendanceRepository.save(attendance);
        }

        try {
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
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.DUPLICATE_CHECK_IN.getCode(), e);
        }
    }

    @Transactional
    public Attendance checkOut(Long attendanceId, String location) {
        return attendanceRepository.findById(attendanceId)
            .map(attendance -> {
                if (attendance.getCheckOutTime() != null) {
                    throw new BusinessException(ErrorCode.ALREADY_CHECKED_OUT.getCode());
                }
                attendance.setCheckOutTime(LocalDateTime.now());
                attendance.setCheckOutLocation(location);
                return attendanceRepository.save(attendance);
            })
            .orElseThrow(() -> new BusinessException(ErrorCode.ATTENDANCE_NOT_FOUND.getCode()));
    }

    @Transactional
    public Attendance markAttendance(Long scheduleId, Long studentId, Attendance.AttendanceStatus status, String markedBy, String notes) {
        Long enrollmentId = findEnrollmentIdByStudentIdAndScheduleId(studentId, scheduleId);

        Optional<Attendance> existingAttendance = attendanceRepository.findByEnrollmentIdAndScheduleId(enrollmentId, scheduleId);

        Attendance attendance;
        if (existingAttendance.isPresent()) {
            attendance = existingAttendance.get();
        } else {
            try {
                attendance = new Attendance();
                Enrollment enrollment = findEnrollment(studentId, scheduleId);
                attendance.setEnrollment(enrollment);
                attendance.setSchedule(scheduleRepository.findById(scheduleId).orElse(null));
                attendance.setStudent(enrollment.getStudent());
                attendance.setCourse(enrollment.getCourse());
                attendance.setAttendanceTime(LocalDateTime.now());
                attendance = attendanceRepository.save(attendance);
            } catch (DataIntegrityViolationException e) {
                attendance = attendanceRepository.findByEnrollmentIdAndScheduleId(enrollmentId, scheduleId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.ATTENDANCE_NOT_FOUND.getCode(), e));
            }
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
            .orElseThrow(() -> new BusinessException(ErrorCode.SCHEDULE_NOT_FOUND.getCode()));
        
        Optional<Enrollment> enrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, schedule.getCourse().getId());
        return enrollment.map(Enrollment::getId).orElseThrow(() -> new BusinessException(ErrorCode.ENROLLMENT_NOT_FOUND.getCode()));
    }

    private Enrollment findEnrollment(Long studentId, Long scheduleId) {
        Schedule schedule = scheduleRepository.findById(scheduleId)
            .orElseThrow(() -> new BusinessException(ErrorCode.SCHEDULE_NOT_FOUND.getCode()));
        
        return enrollmentRepository.findByStudentIdAndCourseId(studentId, schedule.getCourse().getId())
            .orElseThrow(() -> new BusinessException(ErrorCode.ENROLLMENT_NOT_FOUND.getCode()));
    }

    @Transactional(readOnly = true)
    public long countPresentAttendance(Long enrollmentId) {
        return attendanceRepository.countByEnrollmentIdAndStatus(enrollmentId, Attendance.AttendanceStatus.PRESENT);
    }

    @Transactional(readOnly = true)
    public long countAbsentAttendance(Long enrollmentId) {
        return attendanceRepository.countByEnrollmentIdAndStatus(enrollmentId, Attendance.AttendanceStatus.ABSENT);
    }

    @Transactional(readOnly = true)
    public long countLateAttendance(Long enrollmentId) {
        return attendanceRepository.countByEnrollmentIdAndStatus(enrollmentId, Attendance.AttendanceStatus.LATE);
    }

    @Transactional(readOnly = true)
    public double calculateAttendanceRate(Long studentId, Long courseId) {
        List<Schedule> schedules = scheduleRepository.findByCourseId(courseId);
        long totalSchedules;
        
        if (attendanceConfig.isIncludeNonCompletedSchedules()) {
            totalSchedules = schedules.size();
        } else {
            totalSchedules = schedules.stream()
                .filter(s -> s.getStatus() == Schedule.ScheduleStatus.COMPLETED)
                .count();
        }
        
        if (totalSchedules == 0) {
            return 100.0;
        }

        long present = attendanceRepository.countByStudentIdAndCourseIdAndStatus(
            studentId, courseId, Attendance.AttendanceStatus.PRESENT
        );

        long late = attendanceRepository.countByStudentIdAndCourseIdAndStatus(
            studentId, courseId, Attendance.AttendanceStatus.LATE
        );

        return ((double) (present + late * attendanceConfig.getLateScoreWeight()) / totalSchedules) * 100;
    }

    @Transactional(readOnly = true)
    public List<Attendance> getEnrollmentAttendance(Long enrollmentId) {
        return attendanceRepository.findByEnrollmentIdOrderByAttendanceTimeDesc(enrollmentId);
    }
}
