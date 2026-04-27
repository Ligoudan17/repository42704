package com.training.repository;

import com.training.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {

    List<Grade> findByEnrollmentId(Long enrollmentId);

    List<Grade> findByStudentId(Long studentId);

    List<Grade> findByCourseId(Long courseId);

    @Query("SELECT g FROM Grade g WHERE g.student.id = :studentId AND g.course.id = :courseId ORDER BY g.assessmentDate DESC")
    List<Grade> findByStudentIdAndCourseIdOrderByAssessmentDateDesc(
        @Param("studentId") Long studentId,
        @Param("courseId") Long courseId
    );

    @Query("SELECT g FROM Grade g WHERE g.enrollment.id = :enrollmentId ORDER BY g.assessmentDate DESC")
    List<Grade> findByEnrollmentIdOrderByAssessmentDateDesc(@Param("enrollmentId") Long enrollmentId);

    @Query("SELECT AVG(g.score) FROM Grade g WHERE g.enrollment.id = :enrollmentId")
    Optional<Double> findAverageScoreByEnrollmentId(@Param("enrollmentId") Long enrollmentId);

    @Query("SELECT AVG(g.score) FROM Grade g WHERE g.student.id = :studentId AND g.course.id = :courseId")
    Optional<Double> findAverageScoreByStudentIdAndCourseId(
        @Param("studentId") Long studentId,
        @Param("courseId") Long courseId
    );

    @Query("SELECT SUM(g.score * g.weight / 100) FROM Grade g WHERE g.enrollment.id = :enrollmentId")
    Optional<Double> calculateWeightedAverageByEnrollmentId(@Param("enrollmentId") Long enrollmentId);
}