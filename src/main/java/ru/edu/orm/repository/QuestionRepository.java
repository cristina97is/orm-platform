package ru.edu.orm.repository;
import ru.edu.orm.entity.Question;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByQuizId(Long id);
}
