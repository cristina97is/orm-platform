package ru.edu.orm;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.metamodel.EntityType;
import org.hibernate.Hibernate;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.edu.orm.dto.Dtos.*;
import ru.edu.orm.entity.*;
import ru.edu.orm.entity.Module;
import ru.edu.orm.repository.*;
import ru.edu.orm.service.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class PlatformIntegrationTest {
    @Autowired UsersService users;
    @Autowired CatalogService catalog;
    @Autowired LearningService learning;
    @Autowired AssessmentService assessment;
    @Autowired CourseRepository courses;
    @Autowired ModuleRepository modules;
    @Autowired LessonRepository lessons;
    @Autowired UserRepository userRepository;
    @Autowired EnrollmentRepository enrollmentRepository;
    @Autowired TagRepository tags;
    @Autowired SubmissionRepository submissions;
    @Autowired QuizSubmissionRepository quizResults;
    @Autowired AssignmentRepository assignments;
    @Autowired EntityManager em;
    @Autowired TransactionTemplate tx;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;

    Long teacher, student, second, category, course, module, lesson, assignment, quiz, question, correct, wrong;
    String suffix;

    @BeforeEach void fixture() {
        suffix = UUID.randomUUID().toString();
        teacher = users.createUser(new UserInput("Teacher", "t"+suffix+"@example.test", Role.TEACHER)).id();
        student = users.createUser(new UserInput("Student", "s"+suffix+"@example.test", Role.STUDENT)).id();
        second = users.createUser(new UserInput("Second", "r"+suffix+"@example.test", Role.STUDENT)).id();
        category = catalog.createCategory(new CategoryInput("Programming "+suffix)).id();
        course = catalog.createCourse(new CourseInput("ORM", "Course", category, teacher, Set.of())).id();
        module = catalog.createModule(new ModuleInput(course,"JPA",0,"Basics")).id();
        lesson = catalog.createLesson(new LessonInput(module,"Mapping","Entity and Id",0)).id();
        assignment = learning.createAssignment(new AssignmentInput(lesson,"Task","Create an entity",Instant.now().plus(7,ChronoUnit.DAYS),100,teacher)).id();
        quiz = assessment.createQuiz(new QuizInput(module,"Quiz",60)).id();
        question = assessment.createQuestion(new QuestionInput(quiz,"Default collection fetch?",QuestionType.SINGLE_CHOICE)).id();
        correct = assessment.createAnswerOption(new AnswerOptionInput(question,"LAZY",true)).id();
        wrong = assessment.createAnswerOption(new AnswerOptionInput(question,"EAGER",false)).id();
        learning.enroll(course,student);
    }

    @Test void schemaHasSeventeenEntitiesAndJoinTable() {
        assertThat(em.getMetamodel().getEntities()).extracting(EntityType::getName).hasSize(17).contains("Course","LessonSchedule","LessonMaterial");
        assertThat(jdbc.queryForObject("select count(*) from course_tag",Long.class)).isNotNull();
    }
    @Test void courseReadAndUpdate() {
        assertThat(catalog.detail(course).modules()).hasSize(1);
        assertThat(catalog.detail(course).modules().get(0).lessons()).hasSize(1);
        catalog.updateCourse(course,new CourseInput("Updated","New description",category,teacher,Set.of()));
        assertThat(catalog.getCourse(course).title()).isEqualTo("Updated");
    }
    @Test void cascadePersistCourseModuleAndLesson() {
        Long id = tx.execute(status -> {
            Course c = new Course(); c.setTitle("Cascade"); c.setDescription("Persist children");
            c.setTeacher(em.getReference(User.class,teacher)); c.setCategory(em.getReference(Category.class,category));
            Module m = new Module(); m.setTitle("Module"); m.setOrderIndex(0);
            Lesson l = new Lesson(); l.setTitle("Lesson"); l.setContent("Content"); l.setOrderIndex(0);
            m.addLesson(l); c.addModule(m); courses.saveAndFlush(c); return c.getId();
        });
        assertThat(catalog.detail(id).modules().get(0).lessons()).hasSize(1);
    }
    @Test void cascadeDeleteKeepsTeacherCategoryAndTag() {
        Long tag = catalog.createTag(new TagInput("tag-"+suffix)).id();
        catalog.updateCourse(course,new CourseInput("ORM","Course",category,teacher,Set.of(tag)));
        Long submission = learning.submit(assignment,new SubmitInput(student,"solution")).id();
        Long result = assessment.take(quiz,new TakeQuizInput(student,Map.of(question,Set.of(correct)))).id();
        catalog.deleteCourse(course);
        assertThat(courses.findById(course)).isEmpty(); assertThat(modules.findById(module)).isEmpty();
        assertThat(lessons.findById(lesson)).isEmpty(); assertThat(assignments.findById(assignment)).isEmpty();
        assertThat(submissions.findById(submission)).isEmpty(); assertThat(quizResults.findById(result)).isEmpty();
        assertThat(enrollmentRepository.findByCourseId(course)).isEmpty(); assertThat(tags.findById(tag)).isPresent();
        assertThat(userRepository.findById(teacher)).isPresent(); assertThat(catalog.getCategory(category)).isNotNull();
    }
    @Test void manyToManyTagAndSafeTagRemoval() {
        Long tag = catalog.createTag(new TagInput("tag-"+suffix)).id();
        catalog.updateCourse(course,new CourseInput("ORM","Course",category,teacher,Set.of(tag)));
        Long other = catalog.createCourse(new CourseInput("Second","Course",category,teacher,Set.of(tag))).id();
        assertThat(catalog.byTag(tag)).extracting(CourseView::id).containsExactlyInAnyOrder(course,other);
        catalog.deleteTag(tag);
        assertThat(catalog.getCourse(course).tagIds()).isEmpty(); assertThat(catalog.getCourse(other).tagIds()).isEmpty();
    }
    @Test void profileOneToOneAndCrud() {
        Long id = users.createProfile(new ProfileInput(student,"bio",null)).id();
        assertThat(users.getProfile(id).userId()).isEqualTo(student);
        users.updateProfile(id,new ProfileInput(student,"new bio",null));
        assertThat(users.getProfile(id).bio()).isEqualTo("new bio");
        assertThatThrownBy(() -> users.createProfile(new ProfileInput(student,"duplicate",null))).isInstanceOf(ApiException.class).hasMessageContaining("Profile already exists");
        users.deleteProfile(id); assertThat(users.listProfileByUser(student)).isEmpty();
    }
    @Test void lazyCollectionFailsOutsideTransaction() {
        Course detached = tx.execute(status -> {
            Course c = courses.findById(course).orElseThrow();
            assertThat(Hibernate.isInitialized(c.getModules())).isFalse(); return c;
        });
        assertThatThrownBy(() -> detached.getModules().size()).isInstanceOf(LazyInitializationException.class);
    }
    @Test void fetchJoinWorksAfterTransaction() {
        Course detached = tx.execute(status -> courses.findWithModules(course).orElseThrow());
        assertThat(Hibernate.isInitialized(detached.getModules())).isTrue(); assertThat(detached.getModules()).hasSize(1);
    }
    @Test void duplicateEnrollmentRejectedAndUnenrollWorks() {
        assertThatThrownBy(() -> learning.enroll(course,student)).isInstanceOf(ApiException.class).hasMessageContaining("already enrolled");
        assertThat(learning.students(course)).extracting(UserView::id).containsExactly(student);
        assertThat(learning.courses(student)).extracting(CourseView::id).containsExactly(course);
        Long id = learning.listEnrollmentByCourse(course).get(0).id();
        learning.updateEnrollment(id,new EnrollmentUpdate(EnrollmentStatus.COMPLETED));
        assertThat(learning.getEnrollment(id).status()).isEqualTo(EnrollmentStatus.COMPLETED);
        learning.unenroll(course,student); assertThat(learning.students(course)).isEmpty();
    }
    @Test void teacherCannotEnrollAsStudent() {
        assertThatThrownBy(() -> learning.enroll(course,teacher)).isInstanceOf(ApiException.class).hasMessageContaining("STUDENT");
    }
    @Test void assignmentSubmitGradeAndLists() {
        Long id = learning.submit(assignment,new SubmitInput(student,"Solution")).id();
        assertThat(learning.getSubmission(id).score()).isNull();
        learning.grade(id,new GradeInput(teacher,90,"Well done"));
        assertThat(learning.listSubmissionByStudent(student)).extracting(SubmissionView::score).containsExactly(90);
        assertThat(learning.listSubmissionByAssignment(assignment)).hasSize(1);
        assertThat(learning.stats(student).averageAssignmentPercent()).isEqualTo(90.0);
    }
    @Test void duplicateSubmissionAndUnenrolledStudentRejected() {
        learning.submit(assignment,new SubmitInput(student,"First"));
        assertThatThrownBy(() -> learning.submit(assignment,new SubmitInput(student,"Again"))).isInstanceOf(ApiException.class).hasMessageContaining("already submitted");
        assertThatThrownBy(() -> learning.submit(assignment,new SubmitInput(second,"No enrollment"))).isInstanceOf(ApiException.class).hasMessageContaining("not enrolled");
    }
    @Test void invalidGradeAndWrongTeacherRejected() {
        Long id = learning.submit(assignment,new SubmitInput(student,"Work")).id();
        assertThatThrownBy(() -> learning.grade(id,new GradeInput(teacher,101,"Too high"))).isInstanceOf(ApiException.class);
        Long other = users.createUser(new UserInput("Other","o"+suffix+"@example.test",Role.TEACHER)).id();
        assertThatThrownBy(() -> learning.grade(id,new GradeInput(other,80,"Wrong teacher"))).isInstanceOf(ApiException.class).hasMessageContaining("course teacher");
    }
    @Test void quizResultsPersistAndStatsAreAvailable() {
        var result = assessment.take(quiz,new TakeQuizInput(student,Map.of(question,Set.of(correct))));
        assertThat(result.percent()).isEqualTo(100); assertThat(result.passed()).isTrue();
        assertThat(assessment.getQuizSubmission(result.id()).percent()).isEqualTo(result.percent());
        assertThat(assessment.resultsByCourse(course)).hasSize(1);
        assertThat(assessment.listQuizSubmissionByStudent(student)).hasSize(1);
        assertThat(learning.stats(student).averageQuizPercent()).isEqualTo(100.0);
        assertThat(assessment.take(quiz,new TakeQuizInput(student,Map.of(question,Set.of(wrong)))).passed()).isFalse();
    }
    @Test void courseReviewAndScheduleValidation() {
        var review = learning.createCourseReview(new CourseReviewInput(course,student,5,"Good"));
        assertThat(learning.listCourseReviewByCourse(course)).extracting(CourseReviewView::id).contains(review.id());
        Instant time = Instant.now();
        assertThatThrownBy(() -> catalog.createLessonSchedule(new LessonScheduleInput(lesson,time,time,"Online"))).isInstanceOf(ApiException.class);
        var schedule = catalog.createLessonSchedule(new LessonScheduleInput(lesson,time,time.plusSeconds(60),"Online"));
        assertThat(catalog.listLessonScheduleByLesson(lesson)).extracting(LessonScheduleView::id).containsExactly(schedule.id());
    }
    @Test void apiCrudReturnsCorrectStatuses() throws Exception {
        String body = mapper.writeValueAsString(new CategoryInput("REST-"+suffix));
        String json = mvc.perform(post("/api/categories").contentType("application/json").content(body))
            .andExpect(status().isCreated()).andExpect(header().exists("Location")).andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(json).get("id").asLong();
        mvc.perform(get("/api/categories/{id}",id)).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("REST-"+suffix));
        mvc.perform(put("/api/categories/{id}",id).contentType("application/json").content(mapper.writeValueAsString(new CategoryInput("Updated-"+suffix))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated-"+suffix));
        mvc.perform(delete("/api/categories/{id}",id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/categories/{id}",id)).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }
    @Test void apiValidationAndConflict() throws Exception {
        mvc.perform(post("/api/users").contentType("application/json").content("{\"name\":\"\",\"email\":\"bad\",\"role\":\"STUDENT\"}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.email").exists());
        mvc.perform(post("/api/courses/{id}/enroll",course).contentType("application/json").content(mapper.writeValueAsString(new EnrollInput(student))))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));
    }
    @Test void apiQuizDetailsHideCorrectFlagsAndCourseStructureLoads() throws Exception {
        mvc.perform(get("/api/quizzes/{id}/questions",quiz)).andExpect(status().isOk())
            .andExpect(jsonPath("$.questions[0].options[0].correct").doesNotExist());
        mvc.perform(get("/api/courses/{id}/structure",course)).andExpect(status().isOk())
            .andExpect(jsonPath("$.modules[0].lessons[0].lesson.title").value("Mapping"));
    }
}
