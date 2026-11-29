package ru.edu.orm.repository;
import ru.edu.orm.entity.CourseReview;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    List<CourseReview> findByCourseId(Long id);
    List<CourseReview> findByStudentId(Long id);
}
