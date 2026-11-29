package ru.edu.orm.dto;
import ru.edu.orm.entity.*;
import ru.edu.orm.entity.Module;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;
public final class Dtos {
    private Dtos() {}
    public record UserInput(@NotBlank @Size(max=150) String name, @NotBlank @Email @Size(max=254) String email, @NotNull Role role) {}
    public record UserView(Long id, String name, String email, Role role) {}
    public record ProfileInput(@NotNull Long userId, @Size(max=4000) String bio, @Size(max=1000) String avatarUrl) {}
    public record ProfileView(Long id, Long userId, String bio, String avatarUrl) {}
    public record CategoryInput(@NotBlank @Size(max=120) String name) {}
    public record CategoryView(Long id, String name) {}
    public record CourseInput(@NotBlank @Size(max=200) String title, @NotBlank @Size(max=8000) String description, @NotNull Long categoryId, @NotNull Long teacherId, Set<@NotNull Long> tagIds) {}
    public record CourseView(Long id, String title, String description, Long categoryId, Long teacherId, Set<Long> tagIds) {}
    public record EnrollmentView(Long id, Long courseId, Long studentId, Instant enrolledAt, EnrollmentStatus status) {}
    public record ModuleInput(@NotNull Long courseId, @NotBlank @Size(max=200) String title, @NotNull @Min(0) Integer orderIndex, @Size(max=4000) String description) {}
    public record ModuleView(Long id, Long courseId, String title, Integer orderIndex, String description) {}
    public record LessonInput(@NotNull Long moduleId, @NotBlank @Size(max=200) String title, @NotBlank @Size(max=16000) String content, @NotNull @Min(0) Integer orderIndex) {}
    public record LessonView(Long id, Long moduleId, String title, String content, Integer orderIndex) {}
    public record AssignmentInput(@NotNull Long lessonId, @NotBlank @Size(max=200) String title, @NotBlank @Size(max=8000) String description, @NotNull Instant dueDate, @NotNull @Min(1) @Max(1000) Integer maxScore, @NotNull Long teacherId) {}
    public record AssignmentView(Long id, Long lessonId, String title, String description, Instant dueDate, Integer maxScore) {}
    public record SubmissionView(Long id, Long assignmentId, Long studentId, String content, Instant submittedAt, Integer score, String feedback) {}
    public record QuizInput(@NotNull Long moduleId, @NotBlank @Size(max=200) String title, @NotNull @Min(0) @Max(100) Integer passingPercent) {}
    public record QuizView(Long id, Long moduleId, String title, Integer passingPercent) {}
    public record QuestionInput(@NotNull Long quizId, @NotBlank @Size(max=4000) String text, @NotNull QuestionType type) {}
    public record QuestionView(Long id, Long quizId, String text, QuestionType type) {}
    public record AnswerOptionInput(@NotNull Long questionId, @NotBlank @Size(max=2000) String text, @NotNull Boolean correct) {}
    public record AnswerOptionView(Long id, Long questionId, String text, Boolean correct) {}
    public record QuizSubmissionView(Long id, Long quizId, Long studentId, Integer score, Integer totalQuestions, Integer percent, Boolean passed, Instant takenAt) {}
    public record CourseReviewInput(@NotNull Long courseId, @NotNull Long studentId, @NotNull @Min(1) @Max(5) Integer rating, @NotBlank @Size(max=4000) String comment) {}
    public record CourseReviewView(Long id, Long courseId, Long studentId, Integer rating, String comment, Instant createdAt) {}
    public record TagInput(@NotBlank @Size(max=80) String name) {}
    public record TagView(Long id, String name) {}
    public record LessonMaterialInput(@NotNull Long lessonId, @NotBlank @Size(max=200) String title, @NotBlank @Size(max=1000) String url) {}
    public record LessonMaterialView(Long id, Long lessonId, String title, String url) {}
    public record LessonScheduleInput(@NotNull Long lessonId, @NotNull Instant startsAt, @NotNull Instant endsAt, @NotBlank @Size(max=500) String location) {}
    public record LessonScheduleView(Long id, Long lessonId, Instant startsAt, Instant endsAt, String location) {}
    public record EnrollInput(@NotNull Long studentId) {}
    public record EnrollmentUpdate(@NotNull EnrollmentStatus status) {}
    public record SubmitInput(@NotNull Long studentId, @NotBlank @Size(max=16000) String content) {}
    public record GradeInput(@NotNull Long teacherId, @NotNull @Min(0) Integer score, @Size(max=4000) String feedback) {}
    public record TakeQuizInput(@NotNull Long studentId, @NotNull Map<@NotNull Long, @NotNull Set<@NotNull Long>> answers) {}
    public record LessonDetail(LessonView lesson, List<LessonMaterialView> materials, List<LessonScheduleView> schedules, List<AssignmentView> assignments) {}
    public record ModuleDetail(ModuleView module, List<LessonDetail> lessons, Long quizId) {}
    public record CourseDetail(CourseView course, List<ModuleDetail> modules) {}
    public record PublicOption(Long id, String text) {}
    public record PublicQuestion(Long id, String text, QuestionType type, List<PublicOption> options) {}
    public record QuizDetail(QuizView quiz, List<PublicQuestion> questions) {}
    public record StudentStats(Long studentId, long courses, long submittedAssignments, long gradedAssignments, Double averageAssignmentPercent, long quizAttempts, Double averageQuizPercent) {}
    public static UserView view(User e) { return new UserView(e.getId(), e.getName(), e.getEmail(), e.getRole()); }
    public static ProfileView view(Profile e) { return new ProfileView(e.getId(), e.getUser().getId(), e.getBio(), e.getAvatarUrl()); }
    public static CategoryView view(Category e) { return new CategoryView(e.getId(), e.getName()); }
    public static CourseView view(Course e) { return new CourseView(e.getId(), e.getTitle(), e.getDescription(), e.getCategory().getId(), e.getTeacher().getId(), e.getTags().stream().map(Tag::getId).collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new))); }
    public static EnrollmentView view(Enrollment e) { return new EnrollmentView(e.getId(), e.getCourse().getId(), e.getStudent().getId(), e.getEnrolledAt(), e.getStatus()); }
    public static ModuleView view(Module e) { return new ModuleView(e.getId(), e.getCourse().getId(), e.getTitle(), e.getOrderIndex(), e.getDescription()); }
    public static LessonView view(Lesson e) { return new LessonView(e.getId(), e.getModule().getId(), e.getTitle(), e.getContent(), e.getOrderIndex()); }
    public static AssignmentView view(Assignment e) { return new AssignmentView(e.getId(), e.getLesson().getId(), e.getTitle(), e.getDescription(), e.getDueDate(), e.getMaxScore()); }
    public static SubmissionView view(Submission e) { return new SubmissionView(e.getId(), e.getAssignment().getId(), e.getStudent().getId(), e.getContent(), e.getSubmittedAt(), e.getScore(), e.getFeedback()); }
    public static QuizView view(Quiz e) { return new QuizView(e.getId(), e.getModule().getId(), e.getTitle(), e.getPassingPercent()); }
    public static QuestionView view(Question e) { return new QuestionView(e.getId(), e.getQuiz().getId(), e.getText(), e.getType()); }
    public static AnswerOptionView view(AnswerOption e) { return new AnswerOptionView(e.getId(), e.getQuestion().getId(), e.getText(), e.getCorrect()); }
    public static QuizSubmissionView view(QuizSubmission e) { return new QuizSubmissionView(e.getId(), e.getQuiz().getId(), e.getStudent().getId(), e.getScore(), e.getTotalQuestions(), e.getPercent(), e.getPassed(), e.getTakenAt()); }
    public static CourseReviewView view(CourseReview e) { return new CourseReviewView(e.getId(), e.getCourse().getId(), e.getStudent().getId(), e.getRating(), e.getComment(), e.getCreatedAt()); }
    public static TagView view(Tag e) { return new TagView(e.getId(), e.getName()); }
    public static LessonMaterialView view(LessonMaterial e) { return new LessonMaterialView(e.getId(), e.getLesson().getId(), e.getTitle(), e.getUrl()); }
    public static LessonScheduleView view(LessonSchedule e) { return new LessonScheduleView(e.getId(), e.getLesson().getId(), e.getStartsAt(), e.getEndsAt(), e.getLocation()); }
}
