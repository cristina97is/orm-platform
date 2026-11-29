package ru.edu.orm.repository;
import ru.edu.orm.entity.Category;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface CategoryRepository extends JpaRepository<Category, Long> {

}
