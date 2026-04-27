package com.training.service;

import com.training.entity.Course;
import com.training.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    public Course save(Course course) {
        return courseRepository.save(course);
    }

    public void deleteById(Long id) {
        courseRepository.deleteById(id);
    }

    public List<Course> findAllPublished() {
        return courseRepository.findAllPublished();
    }

    public List<Course> findByStatus(Course.CourseStatus status) {
        return courseRepository.findByStatus(status);
    }

    public List<Course> findUpcomingCourses() {
        return courseRepository.findPublishedUpcomingCourses(LocalDate.now());
    }

    public List<Course> findOngoingCourses() {
        return courseRepository.findPublishedOngoingCourses(LocalDate.now());
    }

    public List<Course> searchCourses(String keyword) {
        return courseRepository.searchByKeyword(keyword);
    }

    public List<Course> findByCategory(String category) {
        return courseRepository.findByCategory(category);
    }

    public List<Course> findByInstructorId(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId);
    }

    public Course publishCourse(Long courseId) {
        return courseRepository.findById(courseId)
            .map(course -> {
                course.setStatus(Course.CourseStatus.PUBLISHED);
                return courseRepository.save(course);
            })
            .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));
    }

    public Course cancelCourse(Long courseId) {
        return courseRepository.findById(courseId)
            .map(course -> {
                course.setStatus(Course.CourseStatus.CANCELLED);
                return courseRepository.save(course);
            })
            .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));
    }

    public Course completeCourse(Long courseId) {
        return courseRepository.findById(courseId)
            .map(course -> {
                course.setStatus(Course.CourseStatus.COMPLETED);
                return courseRepository.save(course);
            })
            .orElseThrow(() -> new RuntimeException("Course not found with id: " + courseId));
    }

    public long countEnrollments(Long courseId) {
        return courseRepository.countEnrollmentsByCourseId(courseId);
    }

    public boolean isCourseFull(Long courseId) {
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        
        long currentEnrollments = courseRepository.countEnrollmentsByCourseId(courseId);
        return course.getMaxStudents() != null && currentEnrollments >= course.getMaxStudents();
    }

    public Course updateCourse(Long id, Course courseDetails) {
        return courseRepository.findById(id)
            .map(course -> {
                if (courseDetails.getName() != null) {
                    course.setName(courseDetails.getName());
                }
                if (courseDetails.getCode() != null) {
                    course.setCode(courseDetails.getCode());
                }
                if (courseDetails.getDescription() != null) {
                    course.setDescription(courseDetails.getDescription());
                }
                if (courseDetails.getObjectives() != null) {
                    course.setObjectives(courseDetails.getObjectives());
                }
                if (courseDetails.getSyllabus() != null) {
                    course.setSyllabus(courseDetails.getSyllabus());
                }
                if (courseDetails.getDuration() != null) {
                    course.setDuration(courseDetails.getDuration());
                }
                if (courseDetails.getDurationUnit() != null) {
                    course.setDurationUnit(courseDetails.getDurationUnit());
                }
                if (courseDetails.getPrice() != null) {
                    course.setPrice(courseDetails.getPrice());
                }
                if (courseDetails.getMaxStudents() != null) {
                    course.setMaxStudents(courseDetails.getMaxStudents());
                }
                if (courseDetails.getMinStudents() != null) {
                    course.setMinStudents(courseDetails.getMinStudents());
                }
                if (courseDetails.getInstructor() != null) {
                    course.setInstructor(courseDetails.getInstructor());
                }
                if (courseDetails.getStartDate() != null) {
                    course.setStartDate(courseDetails.getStartDate());
                }
                if (courseDetails.getEndDate() != null) {
                    course.setEndDate(courseDetails.getEndDate());
                }
                if (courseDetails.getLocation() != null) {
                    course.setLocation(courseDetails.getLocation());
                }
                if (courseDetails.getMaterials() != null) {
                    course.setMaterials(courseDetails.getMaterials());
                }
                if (courseDetails.getCategory() != null) {
                    course.setCategory(courseDetails.getCategory());
                }
                if (courseDetails.getCredits() != null) {
                    course.setCredits(courseDetails.getCredits());
                }
                if (courseDetails.getPrerequisites() != null) {
                    course.setPrerequisites(courseDetails.getPrerequisites());
                }
                if (courseDetails.getImageUrl() != null) {
                    course.setImageUrl(courseDetails.getImageUrl());
                }
                if (courseDetails.getSortOrder() != null) {
                    course.setSortOrder(courseDetails.getSortOrder());
                }
                return courseRepository.save(course);
            })
            .orElseThrow(() -> new RuntimeException("Course not found with id: " + id));
    }
}