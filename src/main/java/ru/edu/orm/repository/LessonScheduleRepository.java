package ru.edu.orm.repository;
import ru.edu.orm.entity.LessonSchedule;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface LessonScheduleRepository extends JpaRepository<LessonSchedule, Long> {
    List<LessonSchedule> findByLessonId(Long id);
}
