package com.onlinecourse.courseservice.repo;

import com.onlinecourse.courseservice.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepo extends JpaRepository<Course, Long> {
    List<Course> findAllByInstructorId(Long instructorId);
}
