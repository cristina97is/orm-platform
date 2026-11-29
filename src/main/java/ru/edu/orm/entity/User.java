package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="app_users")
public class User extends BaseEntity {
    @Column(name="name", nullable=false, length=150)
    private String name;
    @Column(name="email", nullable=false, unique=true, length=254)
    private String email;
    @Enumerated(EnumType.STRING)
    @Column(name="role", nullable=false)
    private Role role;
    @OneToOne(mappedBy="user", fetch=FetchType.LAZY, cascade=CascadeType.ALL, orphanRemoval=true)
    private Profile profile;
    @OneToMany(mappedBy="teacher", fetch=FetchType.LAZY)
    private List<Course> coursesTaught = new ArrayList<>();
    @OneToMany(mappedBy="student", fetch=FetchType.LAZY)
    private List<Enrollment> enrollments = new ArrayList<>();
    @OneToMany(mappedBy="student", fetch=FetchType.LAZY)
    private List<Submission> submissions = new ArrayList<>();
    @OneToMany(mappedBy="student", fetch=FetchType.LAZY)
    private List<QuizSubmission> quizSubmissions = new ArrayList<>();
    @OneToMany(mappedBy="student", fetch=FetchType.LAZY)
    private List<CourseReview> reviews = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Profile getProfile() { return profile; }
    public void setProfile(Profile value) { this.profile = value; if (value != null) value.setUser(this); }
    public List<Course> getCoursesTaught() { return coursesTaught; }
    public void addCourse(Course value) { coursesTaught.add(value); value.setTeacher(this); }
    public List<Enrollment> getEnrollments() { return enrollments; }
    public void addEnrollment(Enrollment value) { enrollments.add(value); value.setStudent(this); }
    public List<Submission> getSubmissions() { return submissions; }
    public void addSubmission(Submission value) { submissions.add(value); value.setStudent(this); }
    public List<QuizSubmission> getQuizSubmissions() { return quizSubmissions; }
    public void addQuizSubmission(QuizSubmission value) { quizSubmissions.add(value); value.setStudent(this); }
    public List<CourseReview> getReviews() { return reviews; }
    public void addCourseReview(CourseReview value) { reviews.add(value); value.setStudent(this); }
}
