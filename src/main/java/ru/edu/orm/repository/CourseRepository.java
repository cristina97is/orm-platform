package ru.edu.orm.repository;
import ru.edu.orm.entity.Course;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByCategoryId(Long id);
    List<Course> findByTeacherId(Long id);
    @Query("select distinct c from Course c left join fetch c.modules where c.id = :id")
    Optional<Course> findWithModules(@Param("id") Long id);
    @Query("select distinct c from Course c join c.tags t where t.id = :id")
    List<Course> findByTagId(@Param("id") Long id);
}
