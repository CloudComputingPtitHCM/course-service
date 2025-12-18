package com.onlinecourse.courseservice.controller;
import com.onlinecourse.courseservice.model.CourseResponse;
import com.onlinecourse.courseservice.model.dto.LessonDTO;
import com.onlinecourse.courseservice.model.dto.ModuleDTO;
import com.onlinecourse.courseservice.model.dto.CourseDTO;
import com.onlinecourse.courseservice.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/course-service")
@RequiredArgsConstructor
public class CourseController {


    private final CourseService courseService;

     @GetMapping("course/{id}/chapters")
    public ResponseEntity<?> getCourseChapters(@PathVariable Long id,
                                               @RequestHeader(value = "X-User-Id", required = false) String userId,
                                               @RequestHeader(value = "X-User-Role", required = false) String role) {
        try {
            return ResponseEntity.ok(courseService.getCourseChapters(id, userId != null ? Long.parseLong(userId) : null, role));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("course/alls")
    public ResponseEntity<?> getCourse() {
        try{
            return ResponseEntity.ok(courseService.getAllCourses());
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("course/{id}")
    public ResponseEntity<?> getCourseById(@PathVariable Long id) {
        try{
            return ResponseEntity.ok(courseService.getCourseByIdWithInstructor(id));
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping(value = "course", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addCourse(@ModelAttribute CourseDTO course,
                                       @RequestHeader("X-User-Id") String instructorId,
                                       @RequestHeader("X-User-Role") String role) {
        try{
            // DEBUG log incoming headers (helpful when gateway may not forward role)
            System.out.println("[CourseController] addCourse called. X-User-Id=" + instructorId + ", X-User-Role=" + role);

            // Allow when role is missing (dev convenience). If role is present, require INSTRUCTOR or ADMIN.
            if (role != null && !(role.equalsIgnoreCase("instructor") || role.equalsIgnoreCase("ADMIN"))) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid request");
            }

            return ResponseEntity.ok(courseService.createCourse(course, Long.parseLong(instructorId)));

        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @PutMapping(value = "course/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateCourse(@PathVariable Long id,
                                          @ModelAttribute CourseDTO course,
                                          @RequestHeader("X-User-Id") String instructorId,
                                          @RequestHeader("X-User-Role") String role) {
        try{
            // allow instructor (owner) or ADMIN to update
            return ResponseEntity.ok(courseService.updateCourse(id, course, Long.parseLong(instructorId), role));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("course/{id}")
    public ResponseEntity<?> deleteCourse(@PathVariable Long id,
                                          @RequestHeader("X-User-Id") String instructorId,
                                          @RequestHeader("X-User-Role") String role) {
        try{
            courseService.deleteCourse(id, Long.parseLong(instructorId), role);
            return ResponseEntity.ok().build();
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("course/instructor")
    public ResponseEntity<?> getMyCourse(@RequestHeader("X-User-Id") String userId,
                                         @RequestHeader("X-User-Role") String role) {
        try{
            if(!(role != null && (role.equalsIgnoreCase("instructor") || role.equalsIgnoreCase("ADMIN")))){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid request");
            }
             return ResponseEntity.ok(courseService.getAllCoursesByInstructorId(Long.parseLong(userId)));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/course/{courseId}/module")
    public ResponseEntity<?> createModule(@Valid @RequestBody ModuleDTO module,
                                          @RequestHeader("X-User-Id") String id,
                                          @RequestHeader("X-User-Role") String role,
                                          @PathVariable Long courseId) {
        try{
            if(!(role != null && (role.equalsIgnoreCase("instructor") || role.equalsIgnoreCase("ADMIN")))){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid request");
            }
            return ResponseEntity.ok(courseService.createModule(module, Long.parseLong(id), courseId));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PutMapping("/course/{courseId}/module/{moduleId}")
    public ResponseEntity<?> updateModule(@PathVariable Long courseId,
                                          @PathVariable Long moduleId,
                                          @Valid @RequestBody ModuleDTO module,
                                          @RequestHeader("X-User-Id") String id,
                                          @RequestHeader("X-User-Role") String role) {
        try{
            if(!(role != null && (role.equalsIgnoreCase("instructor") || role.equalsIgnoreCase("ADMIN")))){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid request");
            }
            return ResponseEntity.ok(courseService.updateModule(moduleId, module, Long.parseLong(id), courseId));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/course/{courseId}/module/{moduleId}")
    public ResponseEntity<?> deleteModule(@PathVariable Long courseId,
                                          @PathVariable Long moduleId,
                                          @RequestHeader("X-User-Id") String id,
                                          @RequestHeader("X-User-Role") String role) {
        try{
            if(!(role != null && (role.equalsIgnoreCase("instructor") || role.equalsIgnoreCase("ADMIN")))){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid request");
            }
            courseService.deleteModule(moduleId, Long.parseLong(id), courseId);
            return ResponseEntity.ok().build();
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/course/{id}/module")
    public ResponseEntity<?> getCourseModule(@RequestHeader("X-User-Id") String userId,
                                             @RequestHeader("X-User-Role") String role,
                                             @PathVariable Long id){
        try{
            return ResponseEntity.ok(courseService.getAllModules(Long.parseLong(userId),id, role));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping(value = "/course/{courseId}/module/{moduleId}/lesson", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createLesson(@PathVariable Long courseId,
                                          @PathVariable Long moduleId,
                                          @RequestHeader("X-User-Id") String uid,
                                          @RequestHeader("X-User-Role") String role,
                                          @Valid @ModelAttribute LessonDTO lesson){
        try{
            if(!(role != null && (role.equalsIgnoreCase("instructor") || role.equalsIgnoreCase("ADMIN")))){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid request");
            }
            return ResponseEntity.ok(courseService.createLesson(lesson, Long.parseLong(uid), courseId, moduleId));
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create lesson: " + e.getMessage());
        }
    }

    @GetMapping("/course/{courseId}/module/{moduleId}/lesson")
    public ResponseEntity<?> getLesson(@PathVariable Long courseId,
                                       @PathVariable Long moduleId,
                                       @RequestHeader("X-User-Id") String uid,
                                       @RequestHeader("X-User-Role") String role){
        try{
            return ResponseEntity.ok(courseService.getAllLessons(Long.valueOf(uid),courseId,moduleId,role));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PutMapping(value = "/course/{courseId}/module/{moduleId}/lesson/{lessonId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateLesson(@PathVariable Long courseId,
                                          @PathVariable Long moduleId,
                                          @PathVariable Long lessonId,
                                          @RequestHeader("X-User-Id") String uid,
                                          @RequestHeader("X-User-Role") String role,
                                          @Valid @ModelAttribute LessonDTO lesson){
        try{
            if(!(role != null && (role.equalsIgnoreCase("instructor") || role.equalsIgnoreCase("ADMIN")))){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid request");
            }
            return ResponseEntity.ok(courseService.updateLesson(lessonId, lesson, Long.parseLong(uid), courseId, moduleId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/course/{courseId}/module/{moduleId}/lesson/{lessonId}")
    public ResponseEntity<?> deleteLesson(@PathVariable Long courseId,
                                          @PathVariable Long moduleId,
                                          @PathVariable Long lessonId,
                                          @RequestHeader("X-User-Id") String uid,
                                          @RequestHeader("X-User-Role") String role){
        try{
            if(!(role != null && (role.equalsIgnoreCase("instructor") || role.equalsIgnoreCase("ADMIN")))){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid request");
            }
            courseService.deleteLesson(lessonId, Long.parseLong(uid), courseId, moduleId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("course/payment")
    public ResponseEntity<CourseResponse> getCoursePayment(@RequestParam Long courseId, @RequestParam Long userId){
        return ResponseEntity.ok(courseService.getCoursePayment(courseId, userId));
    }

    @GetMapping("course/quiz")
    public ResponseEntity<CourseResponse> getCourseForQuiz(@RequestParam Long courseId, 
                                                           @RequestParam Long userId,
                                                           @RequestHeader(value = "X-User-Role", required = false) String role){
        return ResponseEntity.ok(courseService.getCourseForQuiz(courseId, userId, role));
    }

    @PostMapping("course/enrolled")
    public ResponseEntity<?> addEnrolled(@RequestParam Long userId, @RequestParam Long courseId){
        try{
            return ResponseEntity.ok(courseService.addEnroll(userId, courseId));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @GetMapping("course/{courseId}/enrolled")
    public ResponseEntity<?> getEnrolledUser(@PathVariable Long courseId,
                                               @RequestHeader("X-User-Id") String userId,
                                               @RequestHeader("X-User-Role") String role){
        try{
            if(!(role != null && (role.equalsIgnoreCase("instructor") || role.equalsIgnoreCase("ADMIN")))){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid request");
            }
            return ResponseEntity.ok(courseService.getEnrolledUsers(courseId, Long.parseLong(userId)));

        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    @GetMapping("course/enrolled")
    public ResponseEntity<?> getEnrolledCourse(@RequestHeader("X-User-Id") String uid,
                                               @RequestHeader("X-User-Role") String role){
        try{
            if(uid == null){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid request");
            }
            return ResponseEntity.ok(courseService.getAccessibleCourses(Long.parseLong(uid), role));
        }catch (Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("course/check-enrollment")
    public ResponseEntity<Boolean> checkEnrollment(@RequestParam Long courseId,
                                                   @RequestParam Long userId){
        try{
            Boolean isEnrolled = courseService.checkEnrollment(courseId, userId);
            return ResponseEntity.ok(isEnrolled);
        }catch (Exception e){
            return ResponseEntity.ok(false);
        }
    }

    @GetMapping("course/count")
    public ResponseEntity<Long> getCourseCount() {
        try {
            return ResponseEntity.ok(courseService.getCourseCount());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(0L);
        }
    }

    @GetMapping("course/enrollment-count")
    public ResponseEntity<Long> getEnrollmentCount() {
        try {
            return ResponseEntity.ok(courseService.getEnrollmentCount());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(0L);
        }
    }

}
