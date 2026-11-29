package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="assignments")
public class Assignment extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="lesson_id", nullable=false)
    private Lesson lesson;
    @Column(name="title", nullable=false, length=200)
    private String title;
    @Column(name="description", nullable=false, length=8000)
    private String description;
    @Column(name="due_date", nullable=false)
    private Instant dueDate;
    @Column(name="max_score", nullable=false)
    private Integer maxScore;
    @OneToMany(mappedBy="assignment", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Submission> submissions = new ArrayList<>();

    public Lesson getLesson() { return lesson; }
    public void setLesson(Lesson lesson) { this.lesson = lesson; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Instant getDueDate() { return dueDate; }
    public void setDueDate(Instant dueDate) { this.dueDate = dueDate; }
    public Integer getMaxScore() { return maxScore; }
    public void setMaxScore(Integer maxScore) { this.maxScore = maxScore; }
    public List<Submission> getSubmissions() { return submissions; }
    public void addSubmission(Submission value) { submissions.add(value); value.setAssignment(this); }
}
