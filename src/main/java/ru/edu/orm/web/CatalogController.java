package ru.edu.orm.web;
import ru.edu.orm.dto.Dtos.*;
import ru.edu.orm.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.net.URI;
import java.util.List;
@RestController @RequestMapping("/api")
public class CatalogController {
    private final CatalogService service;
    public CatalogController(CatalogService service) { this.service=service; }
    private static <T> ResponseEntity<T> created(String path, Long id, T body) { return ResponseEntity.created(URI.create("/api"+path+"/"+id)).body(body); }
    @GetMapping("/categories")
    public List<CategoryView> listCategory() { return service.listCategory(); }
    @GetMapping("/categories/{id}")
    public CategoryView getCategory(@PathVariable Long id) { return service.getCategory(id); }
    @DeleteMapping("/categories/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) { service.deleteCategory(id); }
    @PostMapping("/categories")
    public ResponseEntity<CategoryView> createCategory(@Valid @RequestBody CategoryInput input) { var result = service.createCategory(input); return created("/categories", result.id(), result); }
    @PutMapping("/categories/{id}")
    public CategoryView updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryInput input) { return service.updateCategory(id, input); }
    @GetMapping("/tags")
    public List<TagView> listTag() { return service.listTag(); }
    @GetMapping("/tags/{id}")
    public TagView getTag(@PathVariable Long id) { return service.getTag(id); }
    @DeleteMapping("/tags/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTag(@PathVariable Long id) { service.deleteTag(id); }
    @PostMapping("/tags")
    public ResponseEntity<TagView> createTag(@Valid @RequestBody TagInput input) { var result = service.createTag(input); return created("/tags", result.id(), result); }
    @PutMapping("/tags/{id}")
    public TagView updateTag(@PathVariable Long id, @Valid @RequestBody TagInput input) { return service.updateTag(id, input); }
    @GetMapping("/courses")
    public List<CourseView> listCourse() { return service.listCourse(); }
    @GetMapping("/courses/{id}")
    public CourseView getCourse(@PathVariable Long id) { return service.getCourse(id); }
    @DeleteMapping("/courses/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(@PathVariable Long id) { service.deleteCourse(id); }
    @GetMapping(value="/courses", params={"categoryId", "!teacherId", "!tagId"})
    public List<CourseView> listCourseByCategory(@RequestParam("categoryId") Long id) { return service.listCourseByCategory(id); }
    @GetMapping(value="/courses", params={"teacherId", "!categoryId", "!tagId"})
    public List<CourseView> listCourseByTeacher(@RequestParam("teacherId") Long id) { return service.listCourseByTeacher(id); }
    @PostMapping("/courses")
    public ResponseEntity<CourseView> createCourse(@Valid @RequestBody CourseInput input) { var result = service.createCourse(input); return created("/courses", result.id(), result); }
    @PutMapping("/courses/{id}")
    public CourseView updateCourse(@PathVariable Long id, @Valid @RequestBody CourseInput input) { return service.updateCourse(id, input); }
    @GetMapping("/modules")
    public List<ModuleView> listModule() { return service.listModule(); }
    @GetMapping("/modules/{id}")
    public ModuleView getModule(@PathVariable Long id) { return service.getModule(id); }
    @DeleteMapping("/modules/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(@PathVariable Long id) { service.deleteModule(id); }
    @GetMapping(value="/modules", params="courseId")
    public List<ModuleView> listModuleByCourse(@RequestParam("courseId") Long id) { return service.listModuleByCourse(id); }
    @PostMapping("/modules")
    public ResponseEntity<ModuleView> createModule(@Valid @RequestBody ModuleInput input) { var result = service.createModule(input); return created("/modules", result.id(), result); }
    @PutMapping("/modules/{id}")
    public ModuleView updateModule(@PathVariable Long id, @Valid @RequestBody ModuleInput input) { return service.updateModule(id, input); }
    @GetMapping("/lessons")
    public List<LessonView> listLesson() { return service.listLesson(); }
    @GetMapping("/lessons/{id}")
    public LessonView getLesson(@PathVariable Long id) { return service.getLesson(id); }
    @DeleteMapping("/lessons/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLesson(@PathVariable Long id) { service.deleteLesson(id); }
    @GetMapping(value="/lessons", params="moduleId")
    public List<LessonView> listLessonByModule(@RequestParam("moduleId") Long id) { return service.listLessonByModule(id); }
    @PostMapping("/lessons")
    public ResponseEntity<LessonView> createLesson(@Valid @RequestBody LessonInput input) { var result = service.createLesson(input); return created("/lessons", result.id(), result); }
    @PutMapping("/lessons/{id}")
    public LessonView updateLesson(@PathVariable Long id, @Valid @RequestBody LessonInput input) { return service.updateLesson(id, input); }
    @GetMapping("/lesson-materials")
    public List<LessonMaterialView> listLessonMaterial() { return service.listLessonMaterial(); }
    @GetMapping("/lesson-materials/{id}")
    public LessonMaterialView getLessonMaterial(@PathVariable Long id) { return service.getLessonMaterial(id); }
    @DeleteMapping("/lesson-materials/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLessonMaterial(@PathVariable Long id) { service.deleteLessonMaterial(id); }
    @GetMapping(value="/lesson-materials", params="lessonId")
    public List<LessonMaterialView> listLessonMaterialByLesson(@RequestParam("lessonId") Long id) { return service.listLessonMaterialByLesson(id); }
    @PostMapping("/lesson-materials")
    public ResponseEntity<LessonMaterialView> createLessonMaterial(@Valid @RequestBody LessonMaterialInput input) { var result = service.createLessonMaterial(input); return created("/lesson-materials", result.id(), result); }
    @PutMapping("/lesson-materials/{id}")
    public LessonMaterialView updateLessonMaterial(@PathVariable Long id, @Valid @RequestBody LessonMaterialInput input) { return service.updateLessonMaterial(id, input); }
    @GetMapping("/lesson-schedules")
    public List<LessonScheduleView> listLessonSchedule() { return service.listLessonSchedule(); }
    @GetMapping("/lesson-schedules/{id}")
    public LessonScheduleView getLessonSchedule(@PathVariable Long id) { return service.getLessonSchedule(id); }
    @DeleteMapping("/lesson-schedules/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLessonSchedule(@PathVariable Long id) { service.deleteLessonSchedule(id); }
    @GetMapping(value="/lesson-schedules", params="lessonId")
    public List<LessonScheduleView> listLessonScheduleByLesson(@RequestParam("lessonId") Long id) { return service.listLessonScheduleByLesson(id); }
    @PostMapping("/lesson-schedules")
    public ResponseEntity<LessonScheduleView> createLessonSchedule(@Valid @RequestBody LessonScheduleInput input) { var result = service.createLessonSchedule(input); return created("/lesson-schedules", result.id(), result); }
    @PutMapping("/lesson-schedules/{id}")
    public LessonScheduleView updateLessonSchedule(@PathVariable Long id, @Valid @RequestBody LessonScheduleInput input) { return service.updateLessonSchedule(id, input); }
    @GetMapping("/courses/{id}/structure")
    public CourseDetail structure(@PathVariable Long id) { return service.detail(id); }
    @GetMapping(value="/courses", params={"tagId", "!categoryId", "!teacherId"})
    public List<CourseView> byTag(@RequestParam Long tagId) { return service.byTag(tagId); }
}
