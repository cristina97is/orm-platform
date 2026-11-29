package ru.edu.orm.repository;
import ru.edu.orm.entity.Submission;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignmentId(Long id);
    List<Submission> findByStudentId(Long id);
    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
}
