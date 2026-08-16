package com.campusos.modules.academics.mysql.repository;

import com.campusos.modules.academics.mysql.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
