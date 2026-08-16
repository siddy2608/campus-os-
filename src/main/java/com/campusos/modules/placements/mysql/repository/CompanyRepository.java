package com.campusos.modules.placements.mysql.repository;

import com.campusos.modules.placements.mysql.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {
}
