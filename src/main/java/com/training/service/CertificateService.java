package com.training.service;

import com.training.entity.Certificate;
import com.training.entity.Enrollment;
import com.training.repository.CertificateRepository;
import com.training.repository.EnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class CertificateService {

    @Autowired
    private CertificateRepository certificateRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private GradeService gradeService;

    public List<Certificate> findAll() {
        return certificateRepository.findAll();
    }

    public Optional<Certificate> findById(Long id) {
        return certificateRepository.findById(id);
    }

    public Certificate save(Certificate certificate) {
        return certificateRepository.save(certificate);
    }

    public void deleteById(Long id) {
        certificateRepository.deleteById(id);
    }

    public List<Certificate> findByStudentId(Long studentId) {
        return certificateRepository.findByStudentIdOrderByIssueDateDesc(studentId);
    }

    public List<Certificate> findByCourseId(Long courseId) {
        return certificateRepository.findByCourseId(courseId);
    }

    public Optional<Certificate> findByCertificateNo(String certificateNo) {
        return certificateRepository.findByCertificateNo(certificateNo);
    }

    public Certificate issueCertificate(Long enrollmentId, String issuedBy, String certificateType) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        if (enrollment.getStatus() != Enrollment.EnrollmentStatus.COMPLETED) {
            throw new RuntimeException("Cannot issue certificate: enrollment is not completed");
        }

        if (certificateRepository.existsByEnrollmentId(enrollmentId)) {
            throw new RuntimeException("Certificate already issued for this enrollment");
        }

        Certificate certificate = new Certificate();
        certificate.setCertificateNo(generateCertificateNo());
        certificate.setEnrollment(enrollment);
        certificate.setStudent(enrollment.getStudent());
        certificate.setCourse(enrollment.getCourse());
        certificate.setCertificateType(certificateType != null ? certificateType : "COMPLETION");
        certificate.setCertificateName(enrollment.getCourse().getName() + " 结业证书");
        certificate.setStatus(Certificate.CertificateStatus.ISSUED);
        certificate.setIssueDate(LocalDateTime.now());
        certificate.setIssuedBy(issuedBy);

        return certificateRepository.save(certificate);
    }

    private String generateCertificateNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = LocalDateTime.now().format(formatter);
        String randomPart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "CERT" + datePart + randomPart;
    }

    public Certificate revokeCertificate(Long certificateId, String reason) {
        return certificateRepository.findById(certificateId)
            .map(certificate -> {
                certificate.setStatus(Certificate.CertificateStatus.REVOKED);
                if (reason != null) {
                    certificate.setDescription(reason);
                }
                return certificateRepository.save(certificate);
            })
            .orElseThrow(() -> new RuntimeException("Certificate not found"));
    }

    public List<Certificate> getStudentCertificates(Long studentId) {
        return certificateRepository.findByStudentIdOrderByIssueDateDesc(studentId);
    }

    public List<Certificate> getStudentIssuedCertificates(Long studentId) {
        return certificateRepository.findByStudentIdAndStatusIn(
            studentId,
            java.util.Arrays.asList(Certificate.CertificateStatus.ISSUED)
        );
    }

    public Optional<Certificate> getEnrollmentCertificate(Long enrollmentId) {
        return certificateRepository.findByEnrollmentIdAndStatus(
            enrollmentId,
            Certificate.CertificateStatus.ISSUED
        );
    }

    public boolean canIssueCertificate(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
            .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        if (enrollment.getStatus() != Enrollment.EnrollmentStatus.COMPLETED) {
            return false;
        }

        if (certificateRepository.existsByEnrollmentId(enrollmentId)) {
            return false;
        }

        return true;
    }

    public Certificate updateCertificate(Long id, Certificate certificateDetails) {
        return certificateRepository.findById(id)
            .map(certificate -> {
                if (certificateDetails.getCertificateType() != null) {
                    certificate.setCertificateType(certificateDetails.getCertificateType());
                }
                if (certificateDetails.getCertificateName() != null) {
                    certificate.setCertificateName(certificateDetails.getCertificateName());
                }
                if (certificateDetails.getDescription() != null) {
                    certificate.setDescription(certificateDetails.getDescription());
                }
                if (certificateDetails.getExpiryDate() != null) {
                    certificate.setExpiryDate(certificateDetails.getExpiryDate());
                }
                if (certificateDetails.getCertificateImage() != null) {
                    certificate.setCertificateImage(certificateDetails.getCertificateImage());
                }
                if (certificateDetails.getVerifiedBy() != null) {
                    certificate.setVerifiedBy(certificateDetails.getVerifiedBy());
                }
                return certificateRepository.save(certificate);
            })
            .orElseThrow(() -> new RuntimeException("Certificate not found with id: " + id));
    }
}