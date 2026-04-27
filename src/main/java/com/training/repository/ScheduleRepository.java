package com.training.repository;

import com.training.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    List<Schedule> findByCourseId(Long courseId);

    List<Schedule> findByInstructorId(Long instructorId);

    List<Schedule> findByDate(LocalDate date);

    @Query("SELECT s FROM Schedule s WHERE s.course.id = :courseId ORDER BY s.date ASC, s.startTime ASC")
    List<Schedule> findByCourseIdOrderByDate(@Param("courseId") Long courseId);

    @Query("SELECT s FROM Schedule s WHERE s.instructor.id = :instructorId AND s.date BETWEEN :startDate AND :endDate ORDER BY s.date ASC, s.startTime ASC")
    List<Schedule> findByInstructorAndDateRange(
        @Param("instructorId") Long instructorId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("SELECT s FROM Schedule s WHERE s.date BETWEEN :startDate AND :endDate ORDER BY s.date ASC, s.startTime ASC")
    List<Schedule> findByDateRange(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    @Query("SELECT s FROM Schedule s WHERE s.course.id = :courseId AND s.status IN :statuses ORDER BY s.date ASC")
    List<Schedule> findByCourseIdAndStatusIn(
        @Param("courseId") Long courseId,
        @Param("statuses") List<Schedule.ScheduleStatus> statuses
    );

    @Query("SELECT s FROM Schedule s WHERE s.course.id = :courseId AND s.date = :date")
    List<Schedule> findByCourseIdAndDate(@Param("courseId") Long courseId, @Param("date") LocalDate date);
}