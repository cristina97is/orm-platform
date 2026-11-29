package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="questions")
public class Question extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="quiz_id", nullable=false)
    private Quiz quiz;
    @Column(name="text", nullable=false, length=4000)
    private String text;
    @Enumerated(EnumType.STRING)
    @Column(name="type", nullable=false)
    private QuestionType type;
    @OneToMany(mappedBy="question", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private List<AnswerOption> options = new ArrayList<>();

    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz quiz) { this.quiz = quiz; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public QuestionType getType() { return type; }
    public void setType(QuestionType type) { this.type = type; }
    public List<AnswerOption> getOptions() { return options; }
    public void addAnswerOption(AnswerOption value) { options.add(value); value.setQuestion(this); }
}
