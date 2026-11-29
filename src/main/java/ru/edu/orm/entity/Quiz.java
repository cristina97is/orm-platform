package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="quizzes")
public class Quiz extends BaseEntity {
    @OneToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="module_id", nullable=false, unique=true)
    private Module module;
    @Column(name="title", nullable=false, length=200)
    private String title;
    @Column(name="passing_percent", nullable=false)
    private Integer passingPercent;
    @OneToMany(mappedBy="quiz", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Question> questions = new ArrayList<>();
    @OneToMany(mappedBy="quiz", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private List<QuizSubmission> results = new ArrayList<>();

    public Module getModule() { return module; }
    public void setModule(Module module) { this.module = module; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getPassingPercent() { return passingPercent; }
    public void setPassingPercent(Integer passingPercent) { this.passingPercent = passingPercent; }
    public List<Question> getQuestions() { return questions; }
    public void addQuestion(Question value) { questions.add(value); value.setQuiz(this); }
    public List<QuizSubmission> getResults() { return results; }
    public void addQuizSubmission(QuizSubmission value) { results.add(value); value.setQuiz(this); }
}
