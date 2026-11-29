package ru.edu.orm.service;
import ru.edu.orm.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Objects;
public final class Support {
    private Support() {}
    public static <T extends BaseEntity> T require(JpaRepository<T, Long> repository, Long id, String name) {
        if (id == null) throw ApiException.invalid(name + " id is required");
        return repository.findById(id).orElseThrow(() -> ApiException.notFound(name + " " + id + " not found"));
    }
    public static void role(User user, Role role) {
        if (user.getRole() != role) throw ApiException.forbidden("Required role: " + role);
    }
    public static void teacher(User user, Course course) {
        role(user, Role.TEACHER);
        if (!Objects.equals(user.getId(), course.getTeacher().getId())) throw ApiException.forbidden("Only the course teacher can perform this operation");
    }
    public static void same(Long existing, Long requested) {
        if (!Objects.equals(existing, requested)) throw ApiException.invalid("Parent or owner cannot be changed");
    }
}
