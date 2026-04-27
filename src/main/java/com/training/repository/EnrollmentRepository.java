package com.training.repository;

import com.training.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByStudentId(Long studentId);

    List<Enrollment> findByCourseId(Long courseId);

    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.status IN :statuses ORDER BY e.enrollmentDate DESC")
    List<Enrollment> findByStudentIdAndStatusIn(
        @Param("studentId") Long studentId,
        @Param("statuses") List<Enrollment.EnrollmentStatus> statuses
    );

    @Query("SELECT e FROM Enrollment e WHERE e.course.id = :courseId AND e.status IN :statuses ORDER BY e.enrollmentDate DESC")
    List<Enrollment> findByCourseIdAndStatusIn(
        @Param("courseId") Long courseId,
        @Param("statuses") List<Enrollment.EnrollmentStatus> statuses
    );

    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId ORDER BY e.enrollmentDate DESC")
    List<Enrollment> findByStudentIdOrderByEnrollmentDateDesc(@Param("studentId") Long studentId);

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :courseId AND e.status IN :statuses")
    long countByCourseIdAndStatusIn(
        @Param("courseId") Long courseId,
        @Param("statuses") List<Enrollment.EnrollmentStatus> statuses
    );

    @Query("SELECT e FROM Enrollment e WHERE e.enrollmentDate BETWEEN :startDate AND :endDate")
    List<Enrollment> findByEnrollmentDateBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT e FROM Enrollment e WHERE e.paymentStatus = :paymentStatus")
    List<Enrollment> findByPaymentStatus(@Param("paymentStatus") Enrollment.PaymentStatus paymentStatus);

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.course.status = 'PUBLISHED' ORDER BY e.enrollmentDate DESC")
    List<Enrollment> findStudentActiveEnrollments(@Param("studentId") Long studentId);

    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.completed = true ORDER BY e.completionDate DESC")
    List<Enrollment> findStudentCompletedEnrollments(@Param("studentId") Long studentId);
}