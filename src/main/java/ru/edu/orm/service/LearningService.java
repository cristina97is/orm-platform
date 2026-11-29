package ru.edu.orm.service;
import ru.edu.orm.entity.*;
import ru.edu.orm.entity.Module;
import ru.edu.orm.repository.*;
import ru.edu.orm.dto.Dtos;
import ru.edu.orm.dto.Dtos.*;
import java.time.Instant;
import java.util.*;
import static ru.edu.orm.service.Support.*;
import static ru.edu.orm.dto.Dtos.view;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @Transactional
public class LearningService {
    private final EnrollmentRepository enrollmentRepo;
    private final AssignmentRepository assignmentRepo;
    private final SubmissionRepository submissionRepo;
    private final CourseReviewRepository courseReviewRepo;
    private final UserRepository userRepo;
    private final CourseRepository courseRepo;
    private final LessonRepository lessonRepo;
    private final QuizSubmissionRepository quizSubmissionRepo;
    public LearningService(EnrollmentRepository enrollmentRepo, AssignmentRepository assignmentRepo, SubmissionRepository submissionRepo, CourseReviewRepository courseReviewRepo, UserRepository userRepo, CourseRepository courseRepo, LessonRepository lessonRepo, QuizSubmissionRepository quizSubmissionRepo) {
        this.enrollmentRepo = enrollmentRepo;
        this.assignmentRepo = assignmentRepo;
        this.submissionRepo = submissionRepo;
        this.courseReviewRepo = courseReviewRepo;
        this.userRepo = userRepo;
        this.courseRepo = courseRepo;
        this.lessonRepo = lessonRepo;
        this.quizSubmissionRepo = quizSubmissionRepo;
    }
    @Transactional(readOnly=true)
    public List<EnrollmentView> listEnrollment() { return enrollmentRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public EnrollmentView getEnrollment(Long id) { return view(require(enrollmentRepo, id, "Enrollment")); }
    public void deleteEnrollment(Long id) { require(enrollmentRepo, id, "Enrollment"); enrollmentRepo.deleteById(id); enrollmentRepo.flush(); }
    @Transactional(readOnly=true)
    public List<EnrollmentView> listEnrollmentByCourse(Long id) { return enrollmentRepo.findByCourseId(id).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public List<EnrollmentView> listEnrollmentByStudent(Long id) { return enrollmentRepo.findByStudentId(id).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public List<AssignmentView> listAssignment() { return assignmentRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public AssignmentView getAssignment(Long id) { return view(require(assignmentRepo, id, "Assignment")); }
    public void deleteAssignment(Long id) { require(assignmentRepo, id, "Assignment"); assignmentRepo.deleteById(id); assignmentRepo.flush(); }
    @Transactional(readOnly=true)
    public List<AssignmentView> listAssignmentByLesson(Long id) { return assignmentRepo.findByLessonId(id).stream().map(Dtos::view).toList(); }
    public AssignmentView createAssignment(AssignmentInput input) { Assignment e = new Assignment(); applyAssignment(e, input); e.getLesson().addAssignment(e); return view(assignmentRepo.saveAndFlush(e)); }
    public AssignmentView updateAssignment(Long id, AssignmentInput input) { Assignment e = require(assignmentRepo, id, "Assignment"); applyAssignment(e, input); return view(assignmentRepo.saveAndFlush(e)); }
    private void applyAssignment(Assignment e, AssignmentInput input) {
        if (e.getId() != null) same(e.getLesson().getId(), input.lessonId());
        e.setLesson(require(lessonRepo, input.lessonId(), "Lesson"));
        e.setTitle(input.title());
        e.setDescription(input.description());
        e.setDueDate(input.dueDate());
        e.setMaxScore(input.maxScore());
        teacher(require(userRepo, input.teacherId(), "User"), e.getLesson().getModule().getCourse());
        if (e.getId() != null && e.getSubmissions().stream().anyMatch(s -> s.getScore() != null && s.getScore() > input.maxScore())) throw ApiException.invalid("Max score cannot be below an existing grade");
    }
    @Transactional(readOnly=true)
    public List<SubmissionView> listSubmission() { return submissionRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public SubmissionView getSubmission(Long id) { return view(require(submissionRepo, id, "Submission")); }
    public void deleteSubmission(Long id) { require(submissionRepo, id, "Submission"); submissionRepo.deleteById(id); submissionRepo.flush(); }
    @Transactional(readOnly=true)
    public List<SubmissionView> listSubmissionByAssignment(Long id) { return submissionRepo.findByAssignmentId(id).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public List<SubmissionView> listSubmissionByStudent(Long id) { return submissionRepo.findByStudentId(id).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public List<CourseReviewView> listCourseReview() { return courseReviewRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public CourseReviewView getCourseReview(Long id) { return view(require(courseReviewRepo, id, "CourseReview")); }
    public void deleteCourseReview(Long id) { require(courseReviewRepo, id, "CourseReview"); courseReviewRepo.deleteById(id); courseReviewRepo.flush(); }
    @Transactional(readOnly=true)
    public List<CourseReviewView> listCourseReviewByCourse(Long id) { return courseReviewRepo.findByCourseId(id).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public List<CourseReviewView> listCourseReviewByStudent(Long id) { return courseReviewRepo.findByStudentId(id).stream().map(Dtos::view).toList(); }
    public CourseReviewView createCourseReview(CourseReviewInput input) { CourseReview e = new CourseReview(); applyCourseReview(e, input); e.getCourse().addCourseReview(e); return view(courseReviewRepo.saveAndFlush(e)); }
    public CourseReviewView updateCourseReview(Long id, CourseReviewInput input) { CourseReview e = require(courseReviewRepo, id, "CourseReview"); applyCourseReview(e, input); return view(courseReviewRepo.saveAndFlush(e)); }
    private void applyCourseReview(CourseReview e, CourseReviewInput input) {
        if (e.getId() != null) same(e.getCourse().getId(), input.courseId());
        e.setCourse(require(courseRepo, input.courseId(), "Course"));
        if (e.getId() != null) same(e.getStudent().getId(), input.studentId());
        e.setStudent(require(userRepo, input.studentId(), "User"));
        e.setRating(input.rating());
        e.setComment(input.comment());
        role(e.getStudent(), Role.STUDENT);
        if (!enrollmentRepo.existsByCourseIdAndStudentId(e.getCourse().getId(), e.getStudent().getId())) throw ApiException.forbidden("Student is not enrolled");
        if (e.getId() == null) e.setCreatedAt(Instant.now());
    }
    public EnrollmentView enroll(Long courseId, Long studentId) {
        Course course = require(courseRepo, courseId, "Course");
        User student = require(userRepo, studentId, "User");
        role(student, Role.STUDENT);
        if (enrollmentRepo.existsByCourseIdAndStudentId(courseId, studentId)) throw ApiException.conflict("Student is already enrolled");
        Enrollment e = new Enrollment(); e.setCourse(course); e.setStudent(student); e.setEnrolledAt(Instant.now()); e.setStatus(EnrollmentStatus.ACTIVE);
        return view(enrollmentRepo.saveAndFlush(e));
    }
    public void unenroll(Long courseId, Long studentId) {
        Enrollment e = enrollmentRepo.findByCourseIdAndStudentId(courseId, studentId).orElseThrow(() -> ApiException.notFound("Enrollment not found"));
        enrollmentRepo.delete(e);
    }
    public EnrollmentView updateEnrollment(Long id, EnrollmentUpdate input) {
        Enrollment e = require(enrollmentRepo, id, "Enrollment"); e.setStatus(input.status()); return view(enrollmentRepo.saveAndFlush(e));
    }
    @Transactional(readOnly=true)
    public List<UserView> students(Long courseId) {
        require(courseRepo, courseId, "Course");
        return enrollmentRepo.findByCourseId(courseId).stream().map(e -> view(e.getStudent())).toList();
    }
    @Transactional(readOnly=true)
    public List<CourseView> courses(Long studentId) {
        role(require(userRepo, studentId, "User"), Role.STUDENT);
        return enrollmentRepo.findByStudentId(studentId).stream().map(e -> view(e.getCourse())).toList();
    }
    public SubmissionView submit(Long assignmentId, SubmitInput input) {
        Assignment a = require(assignmentRepo, assignmentId, "Assignment");
        User s = require(userRepo, input.studentId(), "User"); role(s, Role.STUDENT);
        Long courseId = a.getLesson().getModule().getCourse().getId();
        if (!enrollmentRepo.existsByCourseIdAndStudentId(courseId, s.getId())) throw ApiException.forbidden("Student is not enrolled");
        if (submissionRepo.existsByAssignmentIdAndStudentId(assignmentId, s.getId())) throw ApiException.conflict("Assignment already submitted");
        if (Instant.now().isAfter(a.getDueDate())) throw ApiException.invalid("Assignment deadline has passed");
        Submission e = new Submission(); e.setAssignment(a); e.setStudent(s); e.setContent(input.content()); e.setSubmittedAt(Instant.now());
        return view(submissionRepo.saveAndFlush(e));
    }
    public SubmissionView grade(Long id, GradeInput input) {
        Submission e = require(submissionRepo, id, "Submission");
        teacher(require(userRepo, input.teacherId(), "User"), e.getAssignment().getLesson().getModule().getCourse());
        if (input.score() < 0 || input.score() > e.getAssignment().getMaxScore()) throw ApiException.invalid("Score is outside assignment range");
        e.setScore(input.score()); e.setFeedback(input.feedback()); return view(submissionRepo.saveAndFlush(e));
    }
    @Transactional(readOnly=true)
    public StudentStats stats(Long id) {
        role(require(userRepo, id, "User"), Role.STUDENT);
        var work = submissionRepo.findByStudentId(id); var quizzes = quizSubmissionRepo.findByStudentId(id);
        var graded = work.stream().filter(s -> s.getScore() != null).toList();
        Double avg = graded.isEmpty() ? null : graded.stream().mapToDouble(s -> 100.0*s.getScore()/s.getAssignment().getMaxScore()).average().orElseThrow();
        Double quizAvg = quizzes.isEmpty() ? null : quizzes.stream().mapToInt(QuizSubmission::getPercent).average().orElseThrow();
        return new StudentStats(id, enrollmentRepo.findByStudentId(id).size(), work.size(), graded.size(), avg, quizzes.size(), quizAvg);
    }
}
