package com.campusos.modules.admissions.mysql.repository;

import com.campusos.modules.admissions.mysql.entity.EntranceScore;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntranceScoreRepository extends JpaRepository<EntranceScore, Long> {
}
