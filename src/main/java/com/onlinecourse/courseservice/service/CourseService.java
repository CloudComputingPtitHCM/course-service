package com.onlinecourse.courseservice.service;

import com.onlinecourse.courseservice.feign.UserFeign;
import com.onlinecourse.courseservice.model.*;
import com.onlinecourse.courseservice.model.dto.CourseDTO;
import com.onlinecourse.courseservice.model.dto.LessonDTO;
import com.onlinecourse.courseservice.model.dto.ModuleDTO;
import com.onlinecourse.courseservice.repo.CourseModuleRepo;
import com.onlinecourse.courseservice.repo.CourseRepo;
import com.onlinecourse.courseservice.repo.EnrollmentRepo;
import com.onlinecourse.courseservice.repo.LessonRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepo courseRepo;
    private final CourseModuleRepo courseModuleRepo;
    private final EnrollmentRepo enrollmentRepo;
    private final LessonRepo lessonRepo;
    private final CloudinaryService cloudinaryService;
    private final UserFeign userFeign;

    public Course createCourse(CourseDTO course, Long instructorId) {

        String filename = "";
        try{
            if(!course.getThumbnail().isEmpty()){
                filename = cloudinaryService.uploadFile(course.getThumbnail());
            }
            Course newCourse = Course.builder()
                    .title(course.getTitle())
                    .description(course.getDescription())
                    .thumbnail(filename)
                    .price(course.getPrice())
                    .isPublished(course.getIsPublished())
                    .instructorId(instructorId)
                    .createdAt(LocalDate.now())
                    .updatedAt(LocalDate.now())
                    .build();
            return courseRepo.save(newCourse);
        }catch(Exception e){
            throw new RuntimeException(e);
        }

    }

    public List<Course> getAllCourses() {
        try{
            return courseRepo.findAll();
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Course> getAllCoursesByInstructorId(Long instructorId) {
        try{
            return courseRepo.findAllByInstructorId(instructorId);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public CourseModule createModule(ModuleDTO module, Long instructorId, Long courseId) {
        try{
            if(instructorId == null){
                throw new RuntimeException("instructorId is null");
            }
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );
            CourseModule newModule =  CourseModule.builder()
                    .title(module.getTitle())
                    .course(course)
                    .orderIndex(module.getOrderIndex())
                    .build();

            return courseModuleRepo.save(newModule);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public CourseModule updateModule(Long moduleId, ModuleDTO moduleDTO, Long instructorId, Long courseId) {
        try{
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );
            if(!Objects.equals(course.getInstructorId(), instructorId)){
                throw new RuntimeException("Access Denied");
            }
            CourseModule module = courseModuleRepo.findById(moduleId).orElseThrow(
                    () -> new RuntimeException("module not found")
            );
            if(!Objects.equals(module.getCourse().getId(), courseId)){
                throw new RuntimeException("Module does not belong to this course");
            }
            if(moduleDTO.getTitle() != null && !moduleDTO.getTitle().isEmpty()){
                module.setTitle(moduleDTO.getTitle());
            }
            module.setOrderIndex(moduleDTO.getOrderIndex());
            return courseModuleRepo.save(module);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteModule(Long moduleId, Long instructorId, Long courseId) {
        try{
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );
            if(!Objects.equals(course.getInstructorId(), instructorId)){
                throw new RuntimeException("Access Denied");
            }
            CourseModule module = courseModuleRepo.findById(moduleId).orElseThrow(
                    () -> new RuntimeException("module not found")
            );
            if(!Objects.equals(module.getCourse().getId(), courseId)){
                throw new RuntimeException("Module does not belong to this course");
            }
            // Delete all lessons in this module first
            List<Lesson> lessons = lessonRepo.findAllByModuleOrderByOrderIndexAsc(module);
            lessonRepo.deleteAll(lessons);
            // Then delete the module
            courseModuleRepo.delete(module);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public List<CourseModule> getAllModules(Long userId, Long courseId, String role) {
        try{
        Course course = courseRepo.findById(courseId).orElseThrow(
                () -> new RuntimeException("course not found")
        );
        
        // Allow viewing module titles for everyone
        // Only check enrollment when accessing lesson content
        if(role.equalsIgnoreCase("INSTRUCTOR") && !Objects.equals(course.getInstructorId(), userId)){
            throw new RuntimeException("you are not permitted to access this course");
        }

        return courseModuleRepo.findAllByCourse_IdOrderByOrderIndexAsc(courseId);

    }catch (RuntimeException e) {
        throw new RuntimeException(e);}
    }

    public Lesson createLesson(LessonDTO lesson, Long instructorId, Long courseId, Long moduleId) {
        try{
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );
            CourseModule module = courseModuleRepo.findById(moduleId).orElseThrow(
                    () -> new RuntimeException("course module not found")
            );

            if(instructorId == null || !instructorId.equals(course.getInstructorId())){
                throw new RuntimeException("Action denied");
            }

            if(lesson.getContent() == null || lesson.getContent().isEmpty()){
                throw new RuntimeException("lesson content is empty");
            }
            String filename = cloudinaryService.uploadVideo(lesson.getContent());
            Lesson newLesson = Lesson.builder()
                    .title(lesson.getTitle())
                    .contentUrl(filename)
                    .orderIndex(lesson.getOrderIndex())
                    .module(module)
                    .build();
            return lessonRepo.save(newLesson);

        }catch (RuntimeException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public Lesson updateLesson(Long lessonId, LessonDTO lessonDTO, Long instructorId, Long courseId, Long moduleId) {
        try{
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );
            if(instructorId == null || !instructorId.equals(course.getInstructorId())){
                throw new RuntimeException("Action denied");
            }
            courseModuleRepo.findById(moduleId).orElseThrow(
                    () -> new RuntimeException("course module not found")
            );
            Lesson lesson = lessonRepo.findById(lessonId).orElseThrow(
                    () -> new RuntimeException("lesson not found")
            );
            if(!Objects.equals(lesson.getModule().getId(), moduleId)){
                throw new RuntimeException("Lesson does not belong to this module");
            }
            
            if(lessonDTO.getTitle() != null && !lessonDTO.getTitle().isEmpty()){
                lesson.setTitle(lessonDTO.getTitle());
            }
            lesson.setOrderIndex(lessonDTO.getOrderIndex());
            
            // Only upload new video if provided
            if(lessonDTO.getContent() != null && !lessonDTO.getContent().isEmpty()){
                String filename = cloudinaryService.uploadVideo(lessonDTO.getContent());
                lesson.setContentUrl(filename);
            }
            
            return lessonRepo.save(lesson);
        }catch (RuntimeException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteLesson(Long lessonId, Long instructorId, Long courseId, Long moduleId) {
        try{
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );
            if(instructorId == null || !instructorId.equals(course.getInstructorId())){
                throw new RuntimeException("Access Denied");
            }
            courseModuleRepo.findById(moduleId).orElseThrow(
                    () -> new RuntimeException("course module not found")
            );
            Lesson lesson = lessonRepo.findById(lessonId).orElseThrow(
                    () -> new RuntimeException("lesson not found")
            );
            if(!Objects.equals(lesson.getModule().getId(), moduleId)){
                throw new RuntimeException("Lesson does not belong to this module");
            }
            lessonRepo.delete(lesson);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Lesson> getAllLessons(Long userId, Long courseId, Long moduleId, String role) {
        try{
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );
            CourseModule module = courseModuleRepo.findById(moduleId).orElseThrow(
                    () -> new RuntimeException("course module not found")
            );

            if(!enrollmentRepo.existsEnrollmentByCourse_IdAndUserId(courseId, userId) && role.equalsIgnoreCase("STUDENT")){
                throw new RuntimeException("you have not enrolled for this course yet");
            }
            if(role.equalsIgnoreCase("INSTRUCTOR") && !Objects.equals(course.getInstructorId(), userId) || userId == null){
                throw new RuntimeException("you are not permitted to access this course");
            }

            return lessonRepo.findAllByModuleOrderByOrderIndexAsc(module);


        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public CourseResponse getCoursePayment(Long courseId, Long userId){
        try{
            UserInfoResponse userInfoResponse = userFeign.getInstructor(userId).getBody();
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );
            if(Objects.equals(course.getInstructorId(), userId)){
                throw new RuntimeException("you have already enrolled for this course");
            }
            assert userInfoResponse != null;
            return CourseResponse.fromCourse(course, userInfoResponse);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public CourseResponse getCourseForQuiz(Long courseId, Long userId, String role){
        try{
            UserInfoResponse userInfoResponse = userFeign.getInstructor(userId).getBody();
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );
            // Allow ADMIN to access any course
            boolean isAdmin = role != null && role.equalsIgnoreCase("ADMIN");
            if(!Objects.equals(course.getInstructorId(), userId) && !isAdmin){
                throw new RuntimeException("Access Denied");
            }
            assert userInfoResponse != null;
            return CourseResponse.fromCourse(course, userInfoResponse);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public Course updateCourse(Long id, CourseDTO courseDto, Long instructorId, String role) {
        try{
            Course course = courseRepo.findById(id).orElseThrow(() -> new RuntimeException("course not found"));

            // permission: instructor who owns course or ADMIN
            boolean isAdmin = role != null && role.equalsIgnoreCase("ADMIN");
            boolean isInstructorOwner = instructorId != null && instructorId.equals(course.getInstructorId());
            if(!isAdmin && !isInstructorOwner) {
                throw new RuntimeException("Action denied");
            }

            if(courseDto.getTitle() != null && !courseDto.getTitle().isEmpty()) course.setTitle(courseDto.getTitle());
            if(courseDto.getDescription() != null && !courseDto.getDescription().isEmpty()) course.setDescription(courseDto.getDescription());
            if(courseDto.getPrice() != null) course.setPrice(courseDto.getPrice());
            course.setIsPublished(courseDto.getIsPublished());

            // handle thumbnail upload if provided
            if(courseDto.getThumbnail() != null && !courseDto.getThumbnail().isEmpty()){
                String filename = cloudinaryService.uploadFile(courseDto.getThumbnail());
                course.setThumbnail(filename);
            }

            course.setUpdatedAt(LocalDate.now());
            return courseRepo.save(course);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    public void deleteCourse(Long id, Long instructorId, String role) {
        try{
            Course course = courseRepo.findById(id).orElseThrow(() -> new RuntimeException("course not found"));
            boolean isAdmin = role != null && role.equalsIgnoreCase("ADMIN");
            boolean isInstructorOwner = instructorId != null && instructorId.equals(course.getInstructorId());
            if(!isAdmin && !isInstructorOwner) {
                throw new RuntimeException("Action denied");
            }
            courseRepo.delete(course);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    public Enrollment addEnroll(Long userId, Long courseId){
        try{
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );

            if(userId == null){
                throw new RuntimeException("Action denied");
            }

            Enrollment enrollment = Enrollment.builder()
                    .userId(userId)
                    .course(course)
                    .enrolledAt(LocalDate.now())
                    .build();
            return enrollmentRepo.save(enrollment);
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> getEnrolledUsers(Long courseId, Long userId){
        try{
            Course course = courseRepo.findById(courseId).orElseThrow(
                    () -> new RuntimeException("course not found")
            );
            if(!Objects.equals(course.getInstructorId(), userId)){
                throw new RuntimeException("Access Denied");
            }
            List<Enrollment> enrollments = enrollmentRepo.findAllByCourse(course);
            if (enrollments.isEmpty()) {
                return List.of(); // Return empty list if no enrollments
            }
            List<Long> uids = enrollments.stream().map(Enrollment::getUserId).toList();
            ResponseEntity<List<String>> response = userFeign.getEnrolledUsers(uids);
            return response.getBody() != null ? response.getBody() : List.of();
        }catch (RuntimeException e) {
            throw new RuntimeException("Failed to get enrolled users: " + e.getMessage(), e);
        }
    }

    public List<CourseResponse> getEnrolledCourses(Long userId){
        try{
            List<Enrollment> enrollments = enrollmentRepo.findAllByUserId(userId);
            List<Course> courses = enrollments.stream().map(Enrollment::getCourse).toList();
            List<CourseResponse> responses = new ArrayList<>();
            for(Course course : courses){
                UserInfoResponse userInfoResponse = userFeign.getInstructor(course.getInstructorId()).getBody();
                assert userInfoResponse != null;
                CourseResponse courseResponse = CourseResponse.fromCourse(course, userInfoResponse);
                responses.add(courseResponse);
            }
            return responses;
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public List<CourseResponse> getAccessibleCourses(Long userId, String role) {
        try {
            if (role != null && role.equalsIgnoreCase("INSTRUCTOR")) {
                List<Course> courses = courseRepo.findAllByInstructorId(userId);
                return courses.stream().map(course -> {
                    UserInfoResponse instructor = userFeign.getInstructor(course.getInstructorId()).getBody();
                    if (instructor == null) {
                        throw new RuntimeException("Instructor not found for course " + course.getId());
                    }
                    return CourseResponse.fromCourse(course, instructor);
                }).collect(Collectors.toList());
            }

            if (role != null && role.equalsIgnoreCase("ADMIN")) {
                return courseRepo.findAll().stream().map(course -> {
                    UserInfoResponse instructor = userFeign.getInstructor(course.getInstructorId()).getBody();
                    if (instructor == null) {
                        throw new RuntimeException("Instructor not found for course " + course.getId());
                    }
                    return CourseResponse.fromCourse(course, instructor);
                }).collect(Collectors.toList());
            }

            return getEnrolledCourses(userId);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public Course getCourseById(Long id) {
        try{
            return courseRepo.findById(id).orElseThrow(() -> new RuntimeException("Course not found"));
        }catch (RuntimeException e){
            throw new RuntimeException(e);
        }
    }

    public CourseDetailResponse getCourseByIdWithInstructor(Long id) {
        try{
            Course course = courseRepo.findById(id).orElseThrow(() -> new RuntimeException("Course not found"));
            UserInfoResponse instructorInfo = userFeign.getInstructor(course.getInstructorId()).getBody();
            if (instructorInfo == null) {
                throw new RuntimeException("Instructor not found");
            }
            return CourseDetailResponse.fromCourse(course, instructorInfo);
        }catch (RuntimeException e){
            throw new RuntimeException(e);
        }
    }

    public List<ChapterResponse> getCourseChapters(Long courseId, Long userId, String role) {
        try {
            Course course = courseRepo.findById(courseId).orElseThrow(
                () -> new RuntimeException("Course not found")
            );

            // Check enrollment for students
            if (role != null && role.equalsIgnoreCase("STUDENT")) {
                if (userId == null || !enrollmentRepo.existsEnrollmentByCourse_IdAndUserId(courseId, userId)) {
                    throw new RuntimeException("You have not enrolled for this course yet");
                }
            }

            // Check ownership for instructors
            if (role != null && role.equalsIgnoreCase("INSTRUCTOR")) {
                if (userId == null || !Objects.equals(course.getInstructorId(), userId)) {
                    throw new RuntimeException("You are not permitted to access this course");
                }
            }

            // Get all modules for this course
            List<CourseModule> modules = courseModuleRepo.findAllByCourse_IdOrderByOrderIndexAsc(courseId);
            List<ChapterResponse> chapters = new ArrayList<>();

            for (CourseModule module : modules) {
                // Get all lessons for this module
                List<Lesson> lessons = lessonRepo.findAllByModuleOrderByOrderIndexAsc(module);
                
                for (Lesson lesson : lessons) {
                    ChapterResponse chapter = ChapterResponse.builder()
                        .id(lesson.getId())
                        .title(lesson.getTitle())
                        .videoUrl(lesson.getContentUrl())
                        .moduleId(module.getId())
                        .moduleTitle(module.getTitle())
                        .orderIndex(lesson.getOrderIndex())
                        .build();
                    chapters.add(chapter);
                }
            }

            // Sort chapters by module order and then by lesson order
            chapters.sort((a, b) -> {
                CourseModule modA = courseModuleRepo.findById(a.getModuleId()).orElse(null);
                CourseModule modB = courseModuleRepo.findById(b.getModuleId()).orElse(null);
                if (modA != null && modB != null && modA.getOrderIndex() != modB.getOrderIndex()) {
                    return Integer.compare(modA.getOrderIndex(), modB.getOrderIndex());
                }
                return Integer.compare(a.getOrderIndex(), b.getOrderIndex());
            });

            return chapters;
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }

    public Boolean checkEnrollment(Long courseId, Long userId) {
        try {
            return enrollmentRepo.existsEnrollmentByCourse_IdAndUserId(courseId, userId);
        } catch (Exception e) {
            return false;
        }
    }

    public Long getCourseCount() {
        return courseRepo.count();
    }

    public Long getEnrollmentCount() {
        return enrollmentRepo.count();
    }
}






