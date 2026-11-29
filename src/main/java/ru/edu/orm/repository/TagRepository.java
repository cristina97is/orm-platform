package ru.edu.orm.repository;
import ru.edu.orm.entity.Tag;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface TagRepository extends JpaRepository<Tag, Long> {

}
