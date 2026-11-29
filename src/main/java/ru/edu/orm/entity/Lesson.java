package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="lessons", uniqueConstraints=@UniqueConstraint(columnNames={"module_id", "order_index"}))
public class Lesson extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="module_id", nullable=false)
    private Module module;
    @Column(name="title", nullable=false, length=200)
    private String title;
    @Column(name="content", nullable=false, length=16000)
    private String content;
    @Column(name="order_index", nullable=false)
    private Integer orderIndex;
    @OneToMany(mappedBy="lesson", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Assignment> assignments = new ArrayList<>();
    @OneToMany(mappedBy="lesson", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private List<LessonMaterial> materials = new ArrayList<>();
    @OneToMany(mappedBy="lesson", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private List<LessonSchedule> schedules = new ArrayList<>();

    public Module getModule() { return module; }
    public void setModule(Module module) { this.module = module; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    public List<Assignment> getAssignments() { return assignments; }
    public void addAssignment(Assignment value) { assignments.add(value); value.setLesson(this); }
    public List<LessonMaterial> getMaterials() { return materials; }
    public void addLessonMaterial(LessonMaterial value) { materials.add(value); value.setLesson(this); }
    public List<LessonSchedule> getSchedules() { return schedules; }
    public void addLessonSchedule(LessonSchedule value) { schedules.add(value); value.setLesson(this); }
}
