package com.campusos.modules.academics.mysql.repository;

import com.campusos.modules.academics.mysql.entity.AcademicProgram;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcademicProgramRepository extends JpaRepository<AcademicProgram, Long> {

    Optional<AcademicProgram> findByCode(String code);
}
