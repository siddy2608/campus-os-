package com.campusos.modules.fees.mysql.repository;

import com.campusos.modules.fees.mysql.entity.FeeStructure;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {
}
