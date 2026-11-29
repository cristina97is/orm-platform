package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="lesson_schedules")
public class LessonSchedule extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="lesson_id", nullable=false)
    private Lesson lesson;
    @Column(name="starts_at", nullable=false)
    private Instant startsAt;
    @Column(name="ends_at", nullable=false)
    private Instant endsAt;
    @Column(name="location", nullable=false, length=500)
    private String location;

    public Lesson getLesson() { return lesson; }
    public void setLesson(Lesson lesson) { this.lesson = lesson; }
    public Instant getStartsAt() { return startsAt; }
    public void setStartsAt(Instant startsAt) { this.startsAt = startsAt; }
    public Instant getEndsAt() { return endsAt; }
    public void setEndsAt(Instant endsAt) { this.endsAt = endsAt; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
