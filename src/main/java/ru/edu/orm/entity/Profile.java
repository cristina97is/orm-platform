package ru.edu.orm.entity;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
@Entity
@Table(name="profiles")
public class Profile extends BaseEntity {
    @OneToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="user_id", nullable=false, unique=true)
    private User user;
    @Column(name="bio", length=4000)
    private String bio;
    @Column(name="avatar_url", length=1000)
    private String avatarUrl;

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
}
