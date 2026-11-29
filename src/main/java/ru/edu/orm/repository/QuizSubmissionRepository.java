package ru.edu.orm.repository;
import ru.edu.orm.entity.QuizSubmission;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    List<QuizSubmission> findByQuizId(Long id);
    List<QuizSubmission> findByStudentId(Long id);
    List<QuizSubmission> findByQuizModuleCourseId(Long courseId);
}
