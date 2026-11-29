package ru.edu.orm.web;
import ru.edu.orm.dto.Dtos.*;
import ru.edu.orm.service.AssessmentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.net.URI;
import java.util.List;
@RestController @RequestMapping("/api")
public class AssessmentController {
    private final AssessmentService service;
    public AssessmentController(AssessmentService service) { this.service=service; }
    private static <T> ResponseEntity<T> created(String path, Long id, T body) { return ResponseEntity.created(URI.create("/api"+path+"/"+id)).body(body); }
    @GetMapping("/quizzes")
    public List<QuizView> listQuiz() { return service.listQuiz(); }
    @GetMapping("/quizzes/{id}")
    public QuizView getQuiz(@PathVariable Long id) { return service.getQuiz(id); }
    @DeleteMapping("/quizzes/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuiz(@PathVariable Long id) { service.deleteQuiz(id); }
    @GetMapping(value="/quizzes", params="moduleId")
    public List<QuizView> listQuizByModule(@RequestParam("moduleId") Long id) { return service.listQuizByModule(id); }
    @PostMapping("/quizzes")
    public ResponseEntity<QuizView> createQuiz(@Valid @RequestBody QuizInput input) { var result = service.createQuiz(input); return created("/quizzes", result.id(), result); }
    @PutMapping("/quizzes/{id}")
    public QuizView updateQuiz(@PathVariable Long id, @Valid @RequestBody QuizInput input) { return service.updateQuiz(id, input); }
    @GetMapping("/questions")
    public List<QuestionView> listQuestion() { return service.listQuestion(); }
    @GetMapping("/questions/{id}")
    public QuestionView getQuestion(@PathVariable Long id) { return service.getQuestion(id); }
    @DeleteMapping("/questions/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(@PathVariable Long id) { service.deleteQuestion(id); }
    @GetMapping(value="/questions", params="quizId")
    public List<QuestionView> listQuestionByQuiz(@RequestParam("quizId") Long id) { return service.listQuestionByQuiz(id); }
    @PostMapping("/questions")
    public ResponseEntity<QuestionView> createQuestion(@Valid @RequestBody QuestionInput input) { var result = service.createQuestion(input); return created("/questions", result.id(), result); }
    @PutMapping("/questions/{id}")
    public QuestionView updateQuestion(@PathVariable Long id, @Valid @RequestBody QuestionInput input) { return service.updateQuestion(id, input); }
    @GetMapping("/answer-options")
    public List<AnswerOptionView> listAnswerOption() { return service.listAnswerOption(); }
    @GetMapping("/answer-options/{id}")
    public AnswerOptionView getAnswerOption(@PathVariable Long id) { return service.getAnswerOption(id); }
    @DeleteMapping("/answer-options/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAnswerOption(@PathVariable Long id) { service.deleteAnswerOption(id); }
    @GetMapping(value="/answer-options", params="questionId")
    public List<AnswerOptionView> listAnswerOptionByQuestion(@RequestParam("questionId") Long id) { return service.listAnswerOptionByQuestion(id); }
    @PostMapping("/answer-options")
    public ResponseEntity<AnswerOptionView> createAnswerOption(@Valid @RequestBody AnswerOptionInput input) { var result = service.createAnswerOption(input); return created("/answer-options", result.id(), result); }
    @PutMapping("/answer-options/{id}")
    public AnswerOptionView updateAnswerOption(@PathVariable Long id, @Valid @RequestBody AnswerOptionInput input) { return service.updateAnswerOption(id, input); }
    @GetMapping("/quiz-submissions")
    public List<QuizSubmissionView> listQuizSubmission() { return service.listQuizSubmission(); }
    @GetMapping("/quiz-submissions/{id}")
    public QuizSubmissionView getQuizSubmission(@PathVariable Long id) { return service.getQuizSubmission(id); }
    @DeleteMapping("/quiz-submissions/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuizSubmission(@PathVariable Long id) { service.deleteQuizSubmission(id); }
    @GetMapping(value="/quiz-submissions", params={"quizId", "!studentId"})
    public List<QuizSubmissionView> listQuizSubmissionByQuiz(@RequestParam("quizId") Long id) { return service.listQuizSubmissionByQuiz(id); }
    @GetMapping(value="/quiz-submissions", params={"studentId", "!quizId"})
    public List<QuizSubmissionView> listQuizSubmissionByStudent(@RequestParam("studentId") Long id) { return service.listQuizSubmissionByStudent(id); }
    @GetMapping("/quizzes/{id}/questions")
    public QuizDetail detail(@PathVariable Long id) { return service.detail(id); }
    @PostMapping("/quizzes/{id}/take")
    public ResponseEntity<QuizSubmissionView> take(@PathVariable Long id, @Valid @RequestBody TakeQuizInput input) {
        var result = service.take(id, input); return created("/quiz-submissions", result.id(), result);
    }
    @GetMapping("/courses/{id}/quiz-results")
    public List<QuizSubmissionView> byCourse(@PathVariable Long id) { return service.resultsByCourse(id); }
}
