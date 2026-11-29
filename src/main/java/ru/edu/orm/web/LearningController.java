package ru.edu.orm.web;
import ru.edu.orm.dto.Dtos.*;
import ru.edu.orm.service.LearningService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.net.URI;
import java.util.List;
@RestController @RequestMapping("/api")
public class LearningController {
    private final LearningService service;
    public LearningController(LearningService service) { this.service=service; }
    private static <T> ResponseEntity<T> created(String path, Long id, T body) { return ResponseEntity.created(URI.create("/api"+path+"/"+id)).body(body); }
    @GetMapping("/enrollments")
    public List<EnrollmentView> listEnrollment() { return service.listEnrollment(); }
    @GetMapping("/enrollments/{id}")
    public EnrollmentView getEnrollment(@PathVariable Long id) { return service.getEnrollment(id); }
    @DeleteMapping("/enrollments/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEnrollment(@PathVariable Long id) { service.deleteEnrollment(id); }
    @GetMapping(value="/enrollments", params={"courseId", "!studentId"})
    public List<EnrollmentView> listEnrollmentByCourse(@RequestParam("courseId") Long id) { return service.listEnrollmentByCourse(id); }
    @GetMapping(value="/enrollments", params={"studentId", "!courseId"})
    public List<EnrollmentView> listEnrollmentByStudent(@RequestParam("studentId") Long id) { return service.listEnrollmentByStudent(id); }
    @GetMapping("/assignments")
    public List<AssignmentView> listAssignment() { return service.listAssignment(); }
    @GetMapping("/assignments/{id}")
    public AssignmentView getAssignment(@PathVariable Long id) { return service.getAssignment(id); }
    @DeleteMapping("/assignments/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAssignment(@PathVariable Long id) { service.deleteAssignment(id); }
    @GetMapping(value="/assignments", params="lessonId")
    public List<AssignmentView> listAssignmentByLesson(@RequestParam("lessonId") Long id) { return service.listAssignmentByLesson(id); }
    @PostMapping("/assignments")
    public ResponseEntity<AssignmentView> createAssignment(@Valid @RequestBody AssignmentInput input) { var result = service.createAssignment(input); return created("/assignments", result.id(), result); }
    @PutMapping("/assignments/{id}")
    public AssignmentView updateAssignment(@PathVariable Long id, @Valid @RequestBody AssignmentInput input) { return service.updateAssignment(id, input); }
    @GetMapping("/submissions")
    public List<SubmissionView> listSubmission() { return service.listSubmission(); }
    @GetMapping("/submissions/{id}")
    public SubmissionView getSubmission(@PathVariable Long id) { return service.getSubmission(id); }
    @DeleteMapping("/submissions/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubmission(@PathVariable Long id) { service.deleteSubmission(id); }
    @GetMapping(value="/submissions", params={"assignmentId", "!studentId"})
    public List<SubmissionView> listSubmissionByAssignment(@RequestParam("assignmentId") Long id) { return service.listSubmissionByAssignment(id); }
    @GetMapping(value="/submissions", params={"studentId", "!assignmentId"})
    public List<SubmissionView> listSubmissionByStudent(@RequestParam("studentId") Long id) { return service.listSubmissionByStudent(id); }
    @GetMapping("/course-reviews")
    public List<CourseReviewView> listCourseReview() { return service.listCourseReview(); }
    @GetMapping("/course-reviews/{id}")
    public CourseReviewView getCourseReview(@PathVariable Long id) { return service.getCourseReview(id); }
    @DeleteMapping("/course-reviews/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourseReview(@PathVariable Long id) { service.deleteCourseReview(id); }
    @GetMapping(value="/course-reviews", params={"courseId", "!studentId"})
    public List<CourseReviewView> listCourseReviewByCourse(@RequestParam("courseId") Long id) { return service.listCourseReviewByCourse(id); }
    @GetMapping(value="/course-reviews", params={"studentId", "!courseId"})
    public List<CourseReviewView> listCourseReviewByStudent(@RequestParam("studentId") Long id) { return service.listCourseReviewByStudent(id); }
    @PostMapping("/course-reviews")
    public ResponseEntity<CourseReviewView> createCourseReview(@Valid @RequestBody CourseReviewInput input) { var result = service.createCourseReview(input); return created("/course-reviews", result.id(), result); }
    @PutMapping("/course-reviews/{id}")
    public CourseReviewView updateCourseReview(@PathVariable Long id, @Valid @RequestBody CourseReviewInput input) { return service.updateCourseReview(id, input); }
    @PostMapping("/courses/{id}/enroll")
    public ResponseEntity<EnrollmentView> enroll(@PathVariable Long id, @Valid @RequestBody EnrollInput input) {
        var result = service.enroll(id, input.studentId()); return created("/enrollments", result.id(), result);
    }
    @DeleteMapping("/courses/{id}/enroll/{studentId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenroll(@PathVariable Long id, @PathVariable Long studentId) { service.unenroll(id, studentId); }
    @PutMapping("/enrollments/{id}")
    public EnrollmentView updateEnrollment(@PathVariable Long id, @Valid @RequestBody EnrollmentUpdate input) { return service.updateEnrollment(id, input); }
    @GetMapping("/courses/{id}/students")
    public List<UserView> students(@PathVariable Long id) { return service.students(id); }
    @GetMapping("/users/{id}/courses")
    public List<CourseView> courses(@PathVariable Long id) { return service.courses(id); }
    @PostMapping("/assignments/{id}/submit")
    public ResponseEntity<SubmissionView> submit(@PathVariable Long id, @Valid @RequestBody SubmitInput input) {
        var result = service.submit(id, input); return created("/submissions", result.id(), result);
    }
    @PutMapping("/submissions/{id}/grade")
    public SubmissionView grade(@PathVariable Long id, @Valid @RequestBody GradeInput input) { return service.grade(id, input); }
    @GetMapping("/users/{id}/assignments")
    public List<SubmissionView> work(@PathVariable Long id) { return service.listSubmissionByStudent(id); }
    @GetMapping("/users/{id}/stats")
    public StudentStats stats(@PathVariable Long id) { return service.stats(id); }
}
