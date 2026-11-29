package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="courses")
public class Course extends BaseEntity {
    @Column(name="title", nullable=false, length=200)
    private String title;
    @Column(name="description", nullable=false, length=8000)
    private String description;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="category_id", nullable=false)
    private Category category;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="teacher_id", nullable=false)
    private User teacher;
    @OneToMany(mappedBy="course", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    @OrderBy("orderIndex ASC")
    private List<Module> modules = new ArrayList<>();
    @OneToMany(mappedBy="course", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Enrollment> enrollments = new ArrayList<>();
    @OneToMany(mappedBy="course", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private List<CourseReview> reviews = new ArrayList<>();
    @ManyToMany(fetch=FetchType.LAZY)
    @JoinTable(name="course_tag", joinColumns=@JoinColumn(name="course_id"), inverseJoinColumns=@JoinColumn(name="tag_id"))
    private Set<Tag> tags = new LinkedHashSet<>();

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public User getTeacher() { return teacher; }
    public void setTeacher(User teacher) { this.teacher = teacher; }
    public List<Module> getModules() { return modules; }
    public void addModule(Module value) { modules.add(value); value.setCourse(this); }
    public List<Enrollment> getEnrollments() { return enrollments; }
    public void addEnrollment(Enrollment value) { enrollments.add(value); value.setCourse(this); }
    public List<CourseReview> getReviews() { return reviews; }
    public void addCourseReview(CourseReview value) { reviews.add(value); value.setCourse(this); }
    public Set<Tag> getTags() { return tags; }
}
