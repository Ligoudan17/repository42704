package com.training.service;

import com.training.entity.Enrollment;
import com.training.entity.Grade;
import com.training.repository.EnrollmentRepository;
import com.training.repository.GradeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GradeService {

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    public List<Grade> findAll() {
        return gradeRepository.findAll();
    }

    public Optional<Grade> findById(Long id) {
        return gradeRepository.findById(id);
    }

    public Grade save(Grade grade) {
        return gradeRepository.save(grade);
    }

    public void deleteById(Long id) {
        gradeRepository.deleteById(id);
    }

    public List<Grade> findByStudentId(Long studentId) {
        return gradeRepository.findByStudentId(studentId);
    }

    public List<Grade> findByCourseId(Long courseId) {
        return gradeRepository.findByCourseId(courseId);
    }

    public List<Grade> findByEnrollmentId(Long enrollmentId) {
        return gradeRepository.findByEnrollmentIdOrderByAssessmentDateDesc(enrollmentId);
    }

    public List<Grade> getStudentCourseGrades(Long studentId, Long courseId) {
        return gradeRepository.findByStudentIdAndCourseIdOrderByAssessmentDateDesc(studentId, courseId);
    }

    public Grade addGrade(Grade grade, Long enrollmentId, String gradedBy) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        grade.setEnrollment(enrollment);
        grade.setStudent(enrollment.getStudent());
        grade.setCourse(enrollment.getCourse());
        grade.setGradedBy(gradedBy);
        grade.setGradedAt(LocalDateTime.now());
        
        if (grade.getScore() != null && grade.getMaxScore() != null) {
            grade.setGrade(calculateGrade(grade.getScore(), grade.getMaxScore()));
        }

        return gradeRepository.save(grade);
    }

    private String calculateGrade(BigDecimal score, BigDecimal maxScore) {
        if (score == null || maxScore == null || maxScore.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }

        double percentage = score.divide(maxScore, 2, BigDecimal.ROUND_HALF_UP).doubleValue() * 100;

        if (percentage >= 90) {
            return "A";
        } else if (percentage >= 80) {
            return "B";
        } else if (percentage >= 70) {
            return "C";
        } else if (percentage >= 60) {
            return "D";
        } else {
            return "F";
        }
    }

    public Grade updateGrade(Long id, Grade gradeDetails, String gradedBy) {
        return gradeRepository.findById(id)
            .map(grade -> {
                if (gradeDetails.getAssessmentName() != null) {
                    grade.setAssessmentName(gradeDetails.getAssessmentName());
                }
                if (gradeDetails.getAssessmentType() != null) {
                    grade.setAssessmentType(gradeDetails.getAssessmentType());
                }
                if (gradeDetails.getScore() != null) {
                    grade.setScore(gradeDetails.getScore());
                }
                if (gradeDetails.getMaxScore() != null) {
                    grade.setMaxScore(gradeDetails.getMaxScore());
                }
                if (gradeDetails.getWeight() != null) {
                    grade.setWeight(gradeDetails.getWeight());
                }
                if (gradeDetails.getComments() != null) {
                    grade.setComments(gradeDetails.getComments());
                }
                if (gradeDetails.getAssessmentDate() != null) {
                    grade.setAssessmentDate(gradeDetails.getAssessmentDate());
                }

                if (grade.getScore() != null && grade.getMaxScore() != null) {
                    grade.setGrade(calculateGrade(grade.getScore(), grade.getMaxScore()));
                }

                grade.setGradedBy(gradedBy);
                grade.setGradedAt(LocalDateTime.now());

                return gradeRepository.save(grade);
            })
            .orElseThrow(() -> new RuntimeException("Grade not found with id: " + id));
    }

    public double getAverageScore(Long enrollmentId) {
        return gradeRepository.findAverageScoreByEnrollmentId(enrollmentId).orElse(0.0);
    }

    public double getWeightedAverage(Long enrollmentId) {
        return gradeRepository.calculateWeightedAverageByEnrollmentId(enrollmentId).orElse(0.0);
    }

    public BigDecimal getFinalScore(Long enrollmentId) {
        List<Grade> grades = gradeRepository.findByEnrollmentId(enrollmentId);
        
        if (grades.isEmpty()) {
            return null;
        }

        int totalWeight = 0;
        BigDecimal weightedSum = BigDecimal.ZERO;

        for (Grade grade : grades) {
            if (grade.getScore() != null && grade.getMaxScore() != null && grade.getWeight() != null) {
                double percentage = grade.getScore().divide(grade.getMaxScore(), 4, BigDecimal.ROUND_HALF_UP).doubleValue();
                weightedSum = weightedSum.add(BigDecimal.valueOf(percentage * grade.getWeight()));
                totalWeight += grade.getWeight();
            }
        }

        if (totalWeight == 0) {
            return null;
        }

        return weightedSum.divide(BigDecimal.valueOf(totalWeight), 2, BigDecimal.ROUND_HALF_UP)
            .multiply(BigDecimal.valueOf(100));
    }

    public String getFinalGrade(Long enrollmentId) {
        BigDecimal finalScore = getFinalScore(enrollmentId);
        if (finalScore == null) {
            return null;
        }
        return calculateGrade(finalScore, BigDecimal.valueOf(100));
    }
}