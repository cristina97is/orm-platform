package ru.edu.orm.repository;
import ru.edu.orm.entity.Profile;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface ProfileRepository extends JpaRepository<Profile, Long> {
    List<Profile> findByUserId(Long id);
}
