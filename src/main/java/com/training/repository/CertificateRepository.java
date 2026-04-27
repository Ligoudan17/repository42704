package com.training.repository;

import com.training.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    Optional<Certificate> findByCertificateNo(String certificateNo);

    List<Certificate> findByStudentId(Long studentId);

    List<Certificate> findByCourseId(Long courseId);

    List<Certificate> findByEnrollmentId(Long enrollmentId);

    Optional<Certificate> findByEnrollmentIdAndStatus(Long enrollmentId, Certificate.CertificateStatus status);

    @Query("SELECT c FROM Certificate c WHERE c.student.id = :studentId AND c.status IN :statuses ORDER BY c.issueDate DESC")
    List<Certificate> findByStudentIdAndStatusIn(
        @Param("studentId") Long studentId,
        @Param("statuses") List<Certificate.CertificateStatus> statuses
    );

    @Query("SELECT c FROM Certificate c WHERE c.student.id = :studentId ORDER BY c.issueDate DESC")
    List<Certificate> findByStudentIdOrderByIssueDateDesc(@Param("studentId") Long studentId);

    @Query("SELECT c FROM Certificate c WHERE c.issueDate BETWEEN :startDate AND :endDate")
    List<Certificate> findByIssueDateBetween(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    boolean existsByEnrollmentId(Long enrollmentId);
}