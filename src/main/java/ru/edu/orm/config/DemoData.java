package ru.edu.orm.config;
import ru.edu.orm.dto.Dtos.*;
import ru.edu.orm.entity.*;
import ru.edu.orm.repository.UserRepository;
import ru.edu.orm.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
@Component
@ConditionalOnProperty(name="app.demo.enabled", havingValue="true")
public class DemoData implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoData.class);
    private final UserRepository repository;
    private final UsersService users;
    private final CatalogService catalog;
    private final LearningService learning;
    private final AssessmentService assessment;
    public DemoData(UserRepository repository, UsersService users, CatalogService catalog, LearningService learning, AssessmentService assessment) {
        this.repository=repository; this.users=users; this.catalog=catalog; this.learning=learning; this.assessment=assessment;
    }
    @Override @Transactional
    public void run(ApplicationArguments args) {
        if (repository.count() != 0) return;
        Long teacher = users.createUser(new UserInput("Анна Петрова", "teacher@example.test", Role.TEACHER)).id();
        Long student = users.createUser(new UserInput("Иван Смирнов", "student@example.test", Role.STUDENT)).id();
        Long second = users.createUser(new UserInput("Мария Волкова", "student2@example.test", Role.STUDENT)).id();
        users.createProfile(new ProfileInput(teacher,"Преподаватель Java и баз данных",null));
        users.createProfile(new ProfileInput(student,"Изучаю backend-разработку",null));
        Long cat = catalog.createCategory(new CategoryInput("Программирование")).id();
        Long tag = catalog.createTag(new TagInput("Hibernate")).id();
        Long javaTag = catalog.createTag(new TagInput("Java")).id();
        Long course = catalog.createCourse(new CourseInput("Основы ORM и Hibernate","Практический курс по JPA, связям и транзакциям",cat,teacher,Set.of(tag,javaTag))).id();
        Long course2 = catalog.createCourse(new CourseInput("Spring Data JPA","Репозитории и запросы",cat,teacher,Set.of(javaTag))).id();
        Long module = catalog.createModule(new ModuleInput(course,"Основы JPA",0,"Модель данных и контекст персистентности")).id();
        Long module2 = catalog.createModule(new ModuleInput(course,"Связи и загрузка",1,"Lazy loading и запросы")).id();
        Long lesson = catalog.createLesson(new LessonInput(module,"Сущности и идентификаторы","Аннотации @Entity, @Id, @GeneratedValue",0)).id();
        catalog.createLesson(new LessonInput(module,"Контекст персистентности","Жизненный цикл JPA-сущности",1));
        catalog.createLesson(new LessonInput(module2,"Ленивая загрузка","JOIN FETCH и транзакции",0));
        Long extra = catalog.createModule(new ModuleInput(course2,"Репозитории",0,"Spring Data")).id();
        catalog.createLesson(new LessonInput(extra,"JpaRepository","CRUD и запросы",0));
        catalog.createLessonMaterial(new LessonMaterialInput(lesson,"Hibernate ORM documentation","https://hibernate.org/orm/documentation/") );
        Instant start = Instant.now().plus(2,ChronoUnit.DAYS);
        catalog.createLessonSchedule(new LessonScheduleInput(lesson,start,start.plus(90,ChronoUnit.MINUTES),"Онлайн, аудитория 1"));
        learning.enroll(course,student); learning.enroll(course,second); learning.enroll(course2,student);
        Long assignment = learning.createAssignment(new AssignmentInput(lesson,"Создание JPA-сущности","Реализуйте сущность с первичным ключом",Instant.now().plus(30,ChronoUnit.DAYS),100,teacher)).id();
        Long submission = learning.submit(assignment,new SubmitInput(student,"Сущность реализована с @Entity и @Id")).id();
        learning.grade(submission,new GradeInput(teacher,95,"Хорошая работа"));
        Long quiz = assessment.createQuiz(new QuizInput(module2,"Связи JPA",60)).id();
        Long q = assessment.createQuestion(new QuestionInput(quiz,"Какая загрузка используется по умолчанию для OneToMany?",QuestionType.SINGLE_CHOICE)).id();
        Long correct = assessment.createAnswerOption(new AnswerOptionInput(q,"LAZY",true)).id();
        assessment.createAnswerOption(new AnswerOptionInput(q,"EAGER",false));
        Long q2 = assessment.createQuestion(new QuestionInput(quiz,"Какие способы позволяют загрузить данные до закрытия сессии?",QuestionType.MULTIPLE_CHOICE)).id();
        Long a = assessment.createAnswerOption(new AnswerOptionInput(q2,"JOIN FETCH",true)).id();
        Long b = assessment.createAnswerOption(new AnswerOptionInput(q2,"Обращение к коллекции в транзакции",true)).id();
        assessment.createAnswerOption(new AnswerOptionInput(q2,"Закрытие EntityManager",false));
        assessment.take(quiz,new TakeQuizInput(student,Map.of(q,Set.of(correct),q2,Set.of(a,b))));
        learning.createCourseReview(new CourseReviewInput(course,student,5,"Понятные примеры и практические задания"));
        log.info("Demo dataset created: course={}, teacher={}, student={}", course, teacher, student);
    }
}
