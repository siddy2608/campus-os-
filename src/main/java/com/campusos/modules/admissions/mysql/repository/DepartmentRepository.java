package com.campusos.modules.admissions.mysql.repository;

import com.campusos.modules.admissions.mysql.entity.Department;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByCode(String code);
}
