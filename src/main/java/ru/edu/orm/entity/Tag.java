package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="tags")
public class Tag extends BaseEntity {
    @Column(name="name", nullable=false, unique=true, length=80)
    private String name;
    @ManyToMany(mappedBy="tags", fetch=FetchType.LAZY)
    private Set<Course> courses = new LinkedHashSet<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Set<Course> getCourses() { return courses; }
}
