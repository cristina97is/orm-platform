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
public class CatalogService {
    private final UserRepository userRepo;
    private final CategoryRepository categoryRepo;
    private final TagRepository tagRepo;
    private final CourseRepository courseRepo;
    private final ModuleRepository moduleRepo;
    private final LessonRepository lessonRepo;
    private final LessonMaterialRepository lessonMaterialRepo;
    private final LessonScheduleRepository lessonScheduleRepo;
    private final AssignmentRepository assignmentRepo;
    private final QuizRepository quizRepo;
    public CatalogService(UserRepository userRepo, CategoryRepository categoryRepo, TagRepository tagRepo, CourseRepository courseRepo, ModuleRepository moduleRepo, LessonRepository lessonRepo, LessonMaterialRepository lessonMaterialRepo, LessonScheduleRepository lessonScheduleRepo, AssignmentRepository assignmentRepo, QuizRepository quizRepo) {
        this.userRepo = userRepo;
        this.categoryRepo = categoryRepo;
        this.tagRepo = tagRepo;
        this.courseRepo = courseRepo;
        this.moduleRepo = moduleRepo;
        this.lessonRepo = lessonRepo;
        this.lessonMaterialRepo = lessonMaterialRepo;
        this.lessonScheduleRepo = lessonScheduleRepo;
        this.assignmentRepo = assignmentRepo;
        this.quizRepo = quizRepo;
    }
    @Transactional(readOnly=true)
    public List<CategoryView> listCategory() { return categoryRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public CategoryView getCategory(Long id) { return view(require(categoryRepo, id, "Category")); }
    public void deleteCategory(Long id) { require(categoryRepo, id, "Category"); categoryRepo.deleteById(id); categoryRepo.flush(); }
    public CategoryView createCategory(CategoryInput input) { Category e = new Category(); applyCategory(e, input); return view(categoryRepo.saveAndFlush(e)); }
    public CategoryView updateCategory(Long id, CategoryInput input) { Category e = require(categoryRepo, id, "Category"); applyCategory(e, input); return view(categoryRepo.saveAndFlush(e)); }
    private void applyCategory(Category e, CategoryInput input) {
        e.setName(input.name());
    }
    @Transactional(readOnly=true)
    public List<TagView> listTag() { return tagRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public TagView getTag(Long id) { return view(require(tagRepo, id, "Tag")); }
    public void deleteTag(Long id) { Tag e = require(tagRepo, id, "Tag"); for (Course c : new ArrayList<>(e.getCourses())) c.getTags().remove(e); tagRepo.delete(e); tagRepo.flush(); }
    public TagView createTag(TagInput input) { Tag e = new Tag(); applyTag(e, input); return view(tagRepo.saveAndFlush(e)); }
    public TagView updateTag(Long id, TagInput input) { Tag e = require(tagRepo, id, "Tag"); applyTag(e, input); return view(tagRepo.saveAndFlush(e)); }
    private void applyTag(Tag e, TagInput input) {
        e.setName(input.name());
    }
    @Transactional(readOnly=true)
    public List<CourseView> listCourse() { return courseRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public CourseView getCourse(Long id) { return view(require(courseRepo, id, "Course")); }
    public void deleteCourse(Long id) { require(courseRepo, id, "Course"); courseRepo.deleteById(id); courseRepo.flush(); }
    @Transactional(readOnly=true)
    public List<CourseView> listCourseByCategory(Long id) { return courseRepo.findByCategoryId(id).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public List<CourseView> listCourseByTeacher(Long id) { return courseRepo.findByTeacherId(id).stream().map(Dtos::view).toList(); }
    public CourseView createCourse(CourseInput input) { Course e = new Course(); applyCourse(e, input); return view(courseRepo.saveAndFlush(e)); }
    public CourseView updateCourse(Long id, CourseInput input) { Course e = require(courseRepo, id, "Course"); applyCourse(e, input); return view(courseRepo.saveAndFlush(e)); }
    private void applyCourse(Course e, CourseInput input) {
        e.setTitle(input.title());
        e.setDescription(input.description());
        e.setCategory(require(categoryRepo, input.categoryId(), "Category"));
        e.setTeacher(require(userRepo, input.teacherId(), "User"));
        role(e.getTeacher(), Role.TEACHER);
        e.getTags().clear();
        if (input.tagIds() != null) for (Long id : input.tagIds()) e.getTags().add(require(tagRepo, id, "Tag"));
    }
    @Transactional(readOnly=true)
    public List<ModuleView> listModule() { return moduleRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public ModuleView getModule(Long id) { return view(require(moduleRepo, id, "Module")); }
    public void deleteModule(Long id) { require(moduleRepo, id, "Module"); moduleRepo.deleteById(id); moduleRepo.flush(); }
    @Transactional(readOnly=true)
    public List<ModuleView> listModuleByCourse(Long id) { return moduleRepo.findByCourseId(id).stream().map(Dtos::view).toList(); }
    public ModuleView createModule(ModuleInput input) { Module e = new Module(); applyModule(e, input); e.getCourse().addModule(e); return view(moduleRepo.saveAndFlush(e)); }
    public ModuleView updateModule(Long id, ModuleInput input) { Module e = require(moduleRepo, id, "Module"); applyModule(e, input); return view(moduleRepo.saveAndFlush(e)); }
    private void applyModule(Module e, ModuleInput input) {
        if (e.getId() != null) same(e.getCourse().getId(), input.courseId());
        e.setCourse(require(courseRepo, input.courseId(), "Course"));
        e.setTitle(input.title());
        e.setOrderIndex(input.orderIndex());
        e.setDescription(input.description());
    }
    @Transactional(readOnly=true)
    public List<LessonView> listLesson() { return lessonRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public LessonView getLesson(Long id) { return view(require(lessonRepo, id, "Lesson")); }
    public void deleteLesson(Long id) { require(lessonRepo, id, "Lesson"); lessonRepo.deleteById(id); lessonRepo.flush(); }
    @Transactional(readOnly=true)
    public List<LessonView> listLessonByModule(Long id) { return lessonRepo.findByModuleId(id).stream().map(Dtos::view).toList(); }
    public LessonView createLesson(LessonInput input) { Lesson e = new Lesson(); applyLesson(e, input); e.getModule().addLesson(e); return view(lessonRepo.saveAndFlush(e)); }
    public LessonView updateLesson(Long id, LessonInput input) { Lesson e = require(lessonRepo, id, "Lesson"); applyLesson(e, input); return view(lessonRepo.saveAndFlush(e)); }
    private void applyLesson(Lesson e, LessonInput input) {
        if (e.getId() != null) same(e.getModule().getId(), input.moduleId());
        e.setModule(require(moduleRepo, input.moduleId(), "Module"));
        e.setTitle(input.title());
        e.setContent(input.content());
        e.setOrderIndex(input.orderIndex());
    }
    @Transactional(readOnly=true)
    public List<LessonMaterialView> listLessonMaterial() { return lessonMaterialRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public LessonMaterialView getLessonMaterial(Long id) { return view(require(lessonMaterialRepo, id, "LessonMaterial")); }
    public void deleteLessonMaterial(Long id) { require(lessonMaterialRepo, id, "LessonMaterial"); lessonMaterialRepo.deleteById(id); lessonMaterialRepo.flush(); }
    @Transactional(readOnly=true)
    public List<LessonMaterialView> listLessonMaterialByLesson(Long id) { return lessonMaterialRepo.findByLessonId(id).stream().map(Dtos::view).toList(); }
    public LessonMaterialView createLessonMaterial(LessonMaterialInput input) { LessonMaterial e = new LessonMaterial(); applyLessonMaterial(e, input); e.getLesson().addLessonMaterial(e); return view(lessonMaterialRepo.saveAndFlush(e)); }
    public LessonMaterialView updateLessonMaterial(Long id, LessonMaterialInput input) { LessonMaterial e = require(lessonMaterialRepo, id, "LessonMaterial"); applyLessonMaterial(e, input); return view(lessonMaterialRepo.saveAndFlush(e)); }
    private void applyLessonMaterial(LessonMaterial e, LessonMaterialInput input) {
        if (e.getId() != null) same(e.getLesson().getId(), input.lessonId());
        e.setLesson(require(lessonRepo, input.lessonId(), "Lesson"));
        e.setTitle(input.title());
        e.setUrl(input.url());
    }
    @Transactional(readOnly=true)
    public List<LessonScheduleView> listLessonSchedule() { return lessonScheduleRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public LessonScheduleView getLessonSchedule(Long id) { return view(require(lessonScheduleRepo, id, "LessonSchedule")); }
    public void deleteLessonSchedule(Long id) { require(lessonScheduleRepo, id, "LessonSchedule"); lessonScheduleRepo.deleteById(id); lessonScheduleRepo.flush(); }
    @Transactional(readOnly=true)
    public List<LessonScheduleView> listLessonScheduleByLesson(Long id) { return lessonScheduleRepo.findByLessonId(id).stream().map(Dtos::view).toList(); }
    public LessonScheduleView createLessonSchedule(LessonScheduleInput input) { LessonSchedule e = new LessonSchedule(); applyLessonSchedule(e, input); e.getLesson().addLessonSchedule(e); return view(lessonScheduleRepo.saveAndFlush(e)); }
    public LessonScheduleView updateLessonSchedule(Long id, LessonScheduleInput input) { LessonSchedule e = require(lessonScheduleRepo, id, "LessonSchedule"); applyLessonSchedule(e, input); return view(lessonScheduleRepo.saveAndFlush(e)); }
    private void applyLessonSchedule(LessonSchedule e, LessonScheduleInput input) {
        if (e.getId() != null) same(e.getLesson().getId(), input.lessonId());
        e.setLesson(require(lessonRepo, input.lessonId(), "Lesson"));
        e.setStartsAt(input.startsAt());
        e.setEndsAt(input.endsAt());
        e.setLocation(input.location());
        if (!e.getEndsAt().isAfter(e.getStartsAt())) throw ApiException.invalid("End must be after start");
    }
    @Transactional(readOnly=true)
    public CourseDetail detail(Long id) {
        Course c = courseRepo.findWithModules(id).orElseThrow(() -> ApiException.notFound("Course " + id + " not found"));
        var modules = c.getModules().stream().map(m -> new ModuleDetail(view(m),
            m.getLessons().stream().map(l -> new LessonDetail(view(l), l.getMaterials().stream().map(Dtos::view).toList(),
                l.getSchedules().stream().map(Dtos::view).toList(), l.getAssignments().stream().map(Dtos::view).toList())).toList(),
            m.getQuiz() == null ? null : m.getQuiz().getId())).toList();
        return new CourseDetail(view(c), modules);
    }
    @Transactional(readOnly=true)
    public List<CourseView> byTag(Long id) { return courseRepo.findByTagId(id).stream().map(Dtos::view).toList(); }
}
