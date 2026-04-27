package com.training.repository;

import com.training.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByStatus(Course.CourseStatus status);

    List<Course> findByStatusIn(List<Course.CourseStatus> statuses);

    @Query("SELECT c FROM Course c WHERE c.status = 'PUBLISHED' AND c.startDate >= :today ORDER BY c.startDate ASC")
    List<Course> findPublishedUpcomingCourses(@Param("today") LocalDate today);

    @Query("SELECT c FROM Course c WHERE c.status = 'PUBLISHED' AND c.startDate <= :today AND c.endDate >= :today ORDER BY c.startDate ASC")
    List<Course> findPublishedOngoingCourses(@Param("today") LocalDate today);

    @Query("SELECT c FROM Course c WHERE c.name LIKE %:keyword% OR c.code LIKE %:keyword% OR c.description LIKE %:keyword%")
    List<Course> searchByKeyword(@Param("keyword") String keyword);

    List<Course> findByCategory(String category);

    List<Course> findByInstructorId(Long instructorId);

    @Query("SELECT c FROM Course c WHERE c.startDate BETWEEN :startDate AND :endDate")
    List<Course> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :courseId")
    long countEnrollmentsByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT c FROM Course c WHERE c.status = 'PUBLISHED'")
    List<Course> findAllPublished();
}