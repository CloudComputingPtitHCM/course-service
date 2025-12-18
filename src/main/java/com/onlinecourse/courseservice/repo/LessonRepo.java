package com.onlinecourse.courseservice.repo;

import com.onlinecourse.courseservice.model.CourseModule;
import com.onlinecourse.courseservice.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonRepo extends JpaRepository<Lesson, Long> {
    List<Lesson> findAllByModuleOrderByOrderIndexAsc(CourseModule module);
}
