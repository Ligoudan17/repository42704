package com.training.repository;

import com.training.entity.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InstructorRepository extends JpaRepository<Instructor, Long> {

    Optional<Instructor> findByUserId(Long userId);

    List<Instructor> findByDepartment(String department);

    @Query("SELECT i FROM Instructor i WHERE i.name LIKE %:keyword% OR i.email LIKE %:keyword% OR i.phone LIKE %:keyword%")
    List<Instructor> searchByKeyword(@Param("keyword") String keyword);

    List<Instructor> findByWorkStatus(String workStatus);

    @Query("SELECT DISTINCT i FROM Instructor i JOIN i.courses c WHERE c.status = 'PUBLISHED'")
    List<Instructor> findActiveInstructors();
}