package com.daella.hospital_management_system.repository;

import com.daella.hospital_management_system.entity.PatientFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientFeedbackRepository extends JpaRepository<PatientFeedback, Long> {

    Page<PatientFeedback> findByPatientId(Long patientId, Pageable pageable);

    Page<PatientFeedback> findByDoctorId(Long doctorId, Pageable pageable);

    Page<PatientFeedback> findByRating(Integer rating, Pageable pageable);

    Page<PatientFeedback> findByRatingGreaterThanEqual(Integer minRating, Pageable pageable);
}
