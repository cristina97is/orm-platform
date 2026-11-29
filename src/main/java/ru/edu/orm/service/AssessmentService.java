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
public class AssessmentService {
    private final QuizRepository quizRepo;
    private final QuestionRepository questionRepo;
    private final AnswerOptionRepository answerOptionRepo;
    private final QuizSubmissionRepository quizSubmissionRepo;
    private final ModuleRepository moduleRepo;
    private final UserRepository userRepo;
    private final EnrollmentRepository enrollmentRepo;
    public AssessmentService(QuizRepository quizRepo, QuestionRepository questionRepo, AnswerOptionRepository answerOptionRepo, QuizSubmissionRepository quizSubmissionRepo, ModuleRepository moduleRepo, UserRepository userRepo, EnrollmentRepository enrollmentRepo) {
        this.quizRepo = quizRepo;
        this.questionRepo = questionRepo;
        this.answerOptionRepo = answerOptionRepo;
        this.quizSubmissionRepo = quizSubmissionRepo;
        this.moduleRepo = moduleRepo;
        this.userRepo = userRepo;
        this.enrollmentRepo = enrollmentRepo;
    }
    @Transactional(readOnly=true)
    public List<QuizView> listQuiz() { return quizRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public QuizView getQuiz(Long id) { return view(require(quizRepo, id, "Quiz")); }
    public void deleteQuiz(Long id) { require(quizRepo, id, "Quiz"); quizRepo.deleteById(id); quizRepo.flush(); }
    @Transactional(readOnly=true)
    public List<QuizView> listQuizByModule(Long id) { return quizRepo.findByModuleId(id).stream().map(Dtos::view).toList(); }
    public QuizView createQuiz(QuizInput input) { Quiz e = new Quiz(); applyQuiz(e, input); if (e.getModule().getQuiz() != null) throw ApiException.conflict("Module already has a quiz"); e.getModule().setQuiz(e); return view(quizRepo.saveAndFlush(e)); }
    public QuizView updateQuiz(Long id, QuizInput input) { Quiz e = require(quizRepo, id, "Quiz"); applyQuiz(e, input); return view(quizRepo.saveAndFlush(e)); }
    private void applyQuiz(Quiz e, QuizInput input) {
        if (e.getId() != null) same(e.getModule().getId(), input.moduleId());
        e.setModule(require(moduleRepo, input.moduleId(), "Module"));
        e.setTitle(input.title());
        e.setPassingPercent(input.passingPercent());
    }
    @Transactional(readOnly=true)
    public List<QuestionView> listQuestion() { return questionRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public QuestionView getQuestion(Long id) { return view(require(questionRepo, id, "Question")); }
    public void deleteQuestion(Long id) { require(questionRepo, id, "Question"); questionRepo.deleteById(id); questionRepo.flush(); }
    @Transactional(readOnly=true)
    public List<QuestionView> listQuestionByQuiz(Long id) { return questionRepo.findByQuizId(id).stream().map(Dtos::view).toList(); }
    public QuestionView createQuestion(QuestionInput input) { Question e = new Question(); applyQuestion(e, input); e.getQuiz().addQuestion(e); return view(questionRepo.saveAndFlush(e)); }
    public QuestionView updateQuestion(Long id, QuestionInput input) { Question e = require(questionRepo, id, "Question"); applyQuestion(e, input); return view(questionRepo.saveAndFlush(e)); }
    private void applyQuestion(Question e, QuestionInput input) {
        if (e.getId() != null) same(e.getQuiz().getId(), input.quizId());
        e.setQuiz(require(quizRepo, input.quizId(), "Quiz"));
        e.setText(input.text());
        e.setType(input.type());
    }
    @Transactional(readOnly=true)
    public List<AnswerOptionView> listAnswerOption() { return answerOptionRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public AnswerOptionView getAnswerOption(Long id) { return view(require(answerOptionRepo, id, "AnswerOption")); }
    public void deleteAnswerOption(Long id) { require(answerOptionRepo, id, "AnswerOption"); answerOptionRepo.deleteById(id); answerOptionRepo.flush(); }
    @Transactional(readOnly=true)
    public List<AnswerOptionView> listAnswerOptionByQuestion(Long id) { return answerOptionRepo.findByQuestionId(id).stream().map(Dtos::view).toList(); }
    public AnswerOptionView createAnswerOption(AnswerOptionInput input) { AnswerOption e = new AnswerOption(); applyAnswerOption(e, input); e.getQuestion().addAnswerOption(e); return view(answerOptionRepo.saveAndFlush(e)); }
    public AnswerOptionView updateAnswerOption(Long id, AnswerOptionInput input) { AnswerOption e = require(answerOptionRepo, id, "AnswerOption"); applyAnswerOption(e, input); return view(answerOptionRepo.saveAndFlush(e)); }
    private void applyAnswerOption(AnswerOption e, AnswerOptionInput input) {
        if (e.getId() != null) same(e.getQuestion().getId(), input.questionId());
        e.setQuestion(require(questionRepo, input.questionId(), "Question"));
        e.setText(input.text());
        e.setCorrect(input.correct());
    }
    @Transactional(readOnly=true)
    public List<QuizSubmissionView> listQuizSubmission() { return quizSubmissionRepo.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public QuizSubmissionView getQuizSubmission(Long id) { return view(require(quizSubmissionRepo, id, "QuizSubmission")); }
    public void deleteQuizSubmission(Long id) { require(quizSubmissionRepo, id, "QuizSubmission"); quizSubmissionRepo.deleteById(id); quizSubmissionRepo.flush(); }
    @Transactional(readOnly=true)
    public List<QuizSubmissionView> listQuizSubmissionByQuiz(Long id) { return quizSubmissionRepo.findByQuizId(id).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public List<QuizSubmissionView> listQuizSubmissionByStudent(Long id) { return quizSubmissionRepo.findByStudentId(id).stream().map(Dtos::view).toList(); }
    @Transactional(readOnly=true)
    public QuizDetail detail(Long id) {
        Quiz quiz = require(quizRepo, id, "Quiz");
        return new QuizDetail(view(quiz), quiz.getQuestions().stream().map(q -> new PublicQuestion(q.getId(), q.getText(), q.getType(),
            q.getOptions().stream().map(o -> new PublicOption(o.getId(), o.getText())).toList())).toList());
    }
    public QuizSubmissionView take(Long id, TakeQuizInput input) {
        Quiz quiz = require(quizRepo, id, "Quiz"); User student = require(userRepo, input.studentId(), "User"); role(student, Role.STUDENT);
        if (!enrollmentRepo.existsByCourseIdAndStudentId(quiz.getModule().getCourse().getId(), student.getId())) throw ApiException.forbidden("Student is not enrolled");
        Map<Long, QuizScorer.Key> keys = new LinkedHashMap<>();
        for (Question q : quiz.getQuestions()) {
            Set<Long> available = new HashSet<>(), correct = new HashSet<>();
            for (AnswerOption o : q.getOptions()) { available.add(o.getId()); if (o.getCorrect()) correct.add(o.getId()); }
            keys.put(q.getId(), new QuizScorer.Key(q.getType(), available, correct));
        }
        var score = QuizScorer.score(keys, input.answers(), quiz.getPassingPercent());
        QuizSubmission e = new QuizSubmission(); e.setQuiz(quiz); e.setStudent(student); e.setScore(score.score()); e.setTotalQuestions(score.total());
        e.setPercent(score.percent()); e.setPassed(score.passed()); e.setTakenAt(Instant.now());
        return view(quizSubmissionRepo.saveAndFlush(e));
    }
    @Transactional(readOnly=true)
    public List<QuizSubmissionView> resultsByCourse(Long courseId) {
        return quizSubmissionRepo.findByQuizModuleCourseId(courseId).stream().map(Dtos::view).toList();
    }
}
