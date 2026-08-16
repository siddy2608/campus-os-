package com.campusos.modules.admissions.mysql.repository;

import com.campusos.modules.admissions.mysql.entity.Applicant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicantRepository extends JpaRepository<Applicant, Long> {
}
