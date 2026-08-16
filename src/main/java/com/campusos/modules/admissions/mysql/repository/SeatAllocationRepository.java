package com.campusos.modules.admissions.mysql.repository;

import com.campusos.modules.admissions.mysql.entity.SeatAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatAllocationRepository extends JpaRepository<SeatAllocation, Long> {
}
