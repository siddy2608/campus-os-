package com.campusos.modules.admissions.mysql.repository;

import com.campusos.modules.admissions.mysql.entity.Application;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @EntityGraph(attributePaths = {"applicant", "program", "program.department", "entranceScore", "seatAllocation"})
    Optional<Application> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"applicant", "program", "entranceScore"})
    List<Application> findAllByOrderBySubmittedAtDesc();
}
