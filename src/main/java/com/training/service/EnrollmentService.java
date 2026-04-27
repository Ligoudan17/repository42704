package com.training.service;

import com.training.entity.Course;
import com.training.entity.Enrollment;
import com.training.entity.User;
import com.training.repository.CourseRepository;
import com.training.repository.EnrollmentRepository;
import com.training.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    public List<Enrollment> findAll() {
        return enrollmentRepository.findAll();
    }

    public Optional<Enrollment> findById(Long id) {
        return enrollmentRepository.findById(id);
    }

    public Enrollment save(Enrollment enrollment) {
        return enrollmentRepository.save(enrollment);
    }

    public void deleteById(Long id) {
        enrollmentRepository.deleteById(id);
    }

    public List<Enrollment> findByStudentId(Long studentId) {
        return enrollmentRepository.findByStudentIdOrderByEnrollmentDateDesc(studentId);
    }

    public List<Enrollment> findByCourseId(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }

    public Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId) {
        return enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);
    }

    public Enrollment enrollStudent(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student not found"));
        
        Course course = courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));

        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new RuntimeException("Student is already enrolled in this course");
        }

        if (course.getStatus() != Course.CourseStatus.PUBLISHED) {
            throw new RuntimeException("Course is not available for enrollment");
        }

        long currentEnrollments = enrollmentRepository.countByCourseIdAndStatusIn(
            courseId,
            Arrays.asList(Enrollment.EnrollmentStatus.PENDING, Enrollment.EnrollmentStatus.APPROVED)
        );

        if (course.getMaxStudents() != null && currentEnrollments >= course.getMaxStudents()) {
            throw new RuntimeException("Course is full");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(Enrollment.EnrollmentStatus.PENDING);
        enrollment.setPaymentStatus(Enrollment.PaymentStatus.UNPAID);
        enrollment.setPrice(course.getPrice());
        enrollment.setEnrollmentNo(generateEnrollmentNo());
        enrollment.setCompleted(false);

        return enrollmentRepository.save(enrollment);
    }

    private String generateEnrollmentNo() {
        return "ENR" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    public Enrollment approveEnrollment(Long enrollmentId) {
        return enrollmentRepository.findById(enrollmentId)
            .map(enrollment -> {
                enrollment.setStatus(Enrollment.EnrollmentStatus.APPROVED);
                return enrollmentRepository.save(enrollment);
            })
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));
    }

    public Enrollment rejectEnrollment(Long enrollmentId, String reason) {
        return enrollmentRepository.findById(enrollmentId)
            .map(enrollment -> {
                enrollment.setStatus(Enrollment.EnrollmentStatus.REJECTED);
                if (reason != null) {
                    enrollment.setNotes(reason);
                }
                return enrollmentRepository.save(enrollment);
            })
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));
    }

    public Enrollment cancelEnrollment(Long enrollmentId) {
        return enrollmentRepository.findById(enrollmentId)
            .map(enrollment -> {
                if (enrollment.getStatus() == Enrollment.EnrollmentStatus.COMPLETED) {
                    throw new RuntimeException("Cannot cancel completed enrollment");
                }
                enrollment.setStatus(Enrollment.EnrollmentStatus.CANCELLED);
                return enrollmentRepository.save(enrollment);
            })
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));
    }

    public Enrollment processPayment(Long enrollmentId, String paymentMethod) {
        return enrollmentRepository.findById(enrollmentId)
            .map(enrollment -> {
                enrollment.setPaymentStatus(Enrollment.PaymentStatus.FULLY_PAID);
                enrollment.setPaymentMethod(paymentMethod);
                enrollment.setPaidAmount(enrollment.getPrice());
                enrollment.setPaymentDate(LocalDateTime.now());
                return enrollmentRepository.save(enrollment);
            })
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));
    }

    public List<Enrollment> getStudentActiveEnrollments(Long studentId) {
        return enrollmentRepository.findStudentActiveEnrollments(studentId);
    }

    public List<Enrollment> getStudentCompletedEnrollments(Long studentId) {
        return enrollmentRepository.findStudentCompletedEnrollments(studentId);
    }

    public long countEnrollmentsByCourseId(Long courseId) {
        return enrollmentRepository.countByCourseIdAndStatusIn(
            courseId,
            Arrays.asList(Enrollment.EnrollmentStatus.PENDING, Enrollment.EnrollmentStatus.APPROVED)
        );
    }

    public List<Enrollment> getPendingEnrollments() {
        return enrollmentRepository.findByStatusIn(Arrays.asList(Enrollment.EnrollmentStatus.PENDING));
    }

    public List<Enrollment> getApprovedEnrollments() {
        return enrollmentRepository.findByStatusIn(Arrays.asList(Enrollment.EnrollmentStatus.APPROVED));
    }

    public Enrollment completeEnrollment(Long enrollmentId) {
        return enrollmentRepository.findById(enrollmentId)
            .map(enrollment -> {
                enrollment.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
                enrollment.setCompleted(true);
                enrollment.setCompletionDate(LocalDateTime.now());
                return enrollmentRepository.save(enrollment);
            })
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));
    }

    public boolean isStudentEnrolled(Long studentId, Long courseId) {
        return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }
}