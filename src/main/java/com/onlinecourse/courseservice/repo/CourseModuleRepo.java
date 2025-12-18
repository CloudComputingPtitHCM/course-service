package com.onlinecourse.courseservice.repo;

import com.onlinecourse.courseservice.model.CourseModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseModuleRepo extends JpaRepository<CourseModule, Long> {
    List<CourseModule> findAllByCourse_IdOrderByOrderIndexAsc(Long courseId);
}
