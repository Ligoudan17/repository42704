package com.training.repository;

import com.training.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByEnrollmentId(Long enrollmentId);

    List<Attendance> findByStudentId(Long studentId);

    List<Attendance> findByCourseId(Long courseId);

    List<Attendance> findByScheduleId(Long scheduleId);

    Optional<Attendance> findByEnrollmentIdAndScheduleId(Long enrollmentId, Long scheduleId);

    @Query("SELECT a FROM Attendance a WHERE a.student.id = :studentId AND a.course.id = :courseId ORDER BY a.attendanceTime DESC")
    List<Attendance> findByStudentIdAndCourseIdOrderByAttendanceTimeDesc(
        @Param("studentId") Long studentId,
        @Param("courseId") Long courseId
    );

    @Query("SELECT a FROM Attendance a WHERE a.schedule.id = :scheduleId ORDER BY a.attendanceTime DESC")
    List<Attendance> findByScheduleIdOrderByAttendanceTimeDesc(@Param("scheduleId") Long scheduleId);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.enrollment.id = :enrollmentId AND a.status = :status")
    long countByEnrollmentIdAndStatus(@Param("enrollmentId") Long enrollmentId, @Param("status") Attendance.AttendanceStatus status);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId AND a.course.id = :courseId AND a.status = :status")
    long countByStudentIdAndCourseIdAndStatus(
        @Param("studentId") Long studentId,
        @Param("courseId") Long courseId,
        @Param("status") Attendance.AttendanceStatus status
    );

    @Query("SELECT a FROM Attendance a WHERE a.attendanceTime BETWEEN :startDate AND :endDate")
    List<Attendance> findByAttendanceTimeBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT a FROM Attendance a WHERE a.enrollment.id = :enrollmentId ORDER BY a.attendanceTime DESC")
    List<Attendance> findByEnrollmentIdOrderByAttendanceTimeDesc(@Param("enrollmentId") Long enrollmentId);
}