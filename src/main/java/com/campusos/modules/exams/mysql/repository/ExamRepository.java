package com.campusos.modules.exams.mysql.repository;

import com.campusos.modules.exams.mysql.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamRepository extends JpaRepository<Exam, Long> {
}
