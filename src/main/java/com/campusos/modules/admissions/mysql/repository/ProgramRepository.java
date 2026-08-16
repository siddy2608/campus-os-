package com.campusos.modules.admissions.mysql.repository;

import com.campusos.modules.admissions.mysql.entity.Program;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgramRepository extends JpaRepository<Program, Long> {

    Optional<Program> findByCode(String code);
}
