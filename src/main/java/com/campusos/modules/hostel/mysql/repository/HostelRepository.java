package com.campusos.modules.hostel.mysql.repository;

import com.campusos.modules.hostel.mysql.entity.Hostel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HostelRepository extends JpaRepository<Hostel, Long> {
}
