package com.onlinecourse.courseservice.repo;

import com.onlinecourse.courseservice.model.Course;
import com.onlinecourse.courseservice.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepo extends JpaRepository<Enrollment, Long> {
    Boolean existsEnrollmentByCourse_IdAndUserId(Long courseId, Long userId);

    List<Enrollment> findAllByCourse(Course course);

    List<Enrollment> findAllByUserId(Long userId);
}
