package ru.edu.orm.repository;
import ru.edu.orm.entity.Module;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface ModuleRepository extends JpaRepository<Module, Long> {
    List<Module> findByCourseId(Long id);
}
