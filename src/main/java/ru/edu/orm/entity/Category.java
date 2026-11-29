package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="categories")
public class Category extends BaseEntity {
    @Column(name="name", nullable=false, unique=true, length=120)
    private String name;
    @OneToMany(mappedBy="category", fetch=FetchType.LAZY)
    private List<Course> courses = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Course> getCourses() { return courses; }
    public void addCourse(Course value) { courses.add(value); value.setCategory(this); }
}
