package ru.edu.orm.repository;
import ru.edu.orm.entity.Enrollment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByCourseId(Long id);
    List<Enrollment> findByStudentId(Long id);
    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);
    Optional<Enrollment> findByCourseIdAndStudentId(Long courseId, Long studentId);
}
