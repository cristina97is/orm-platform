package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="course_modules", uniqueConstraints=@UniqueConstraint(columnNames={"course_id", "order_index"}))
public class Module extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="course_id", nullable=false)
    private Course course;
    @Column(name="title", nullable=false, length=200)
    private String title;
    @Column(name="order_index", nullable=false)
    private Integer orderIndex;
    @Column(name="description", length=4000)
    private String description;
    @OneToMany(mappedBy="module", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    @OrderBy("orderIndex ASC")
    private List<Lesson> lessons = new ArrayList<>();
    @OneToOne(mappedBy="module", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private Quiz quiz;

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<Lesson> getLessons() { return lessons; }
    public void addLesson(Lesson value) { lessons.add(value); value.setModule(this); }
    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz value) { this.quiz = value; if (value != null) value.setModule(this); }
}
