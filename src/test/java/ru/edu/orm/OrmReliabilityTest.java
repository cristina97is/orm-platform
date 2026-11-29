package ru.edu.orm;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;
import ru.edu.orm.entity.Category;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class OrmReliabilityTest {
    @Autowired EntityManager em;
    @Autowired EntityManagerFactory emf;
    @Autowired TransactionTemplate tx;
    @Autowired JdbcTemplate jdbc;

    @Test
    void transactionRollsBackFlushedInsert() {
        String name = "Rollback-" + UUID.randomUUID();
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            Category category = new Category();
            category.setName(name);
            em.persist(category);
            em.flush();
            assertThat(category.getId()).isNotNull();
            throw new IllegalStateException("Intentional rollback");
        })).isInstanceOf(IllegalStateException.class)
            .hasMessage("Intentional rollback");

        assertThat(jdbc.queryForObject(
            "select count(*) from categories where name = ?", Long.class, name))
            .isZero();
    }

    @Test
    void optimisticLockRejectsStaleConcurrentUpdate() {
        String name = "Lock-" + UUID.randomUUID();
        Long id = tx.execute(status -> {
            Category category = new Category();
            category.setName(name);
            em.persist(category);
            em.flush();
            return category.getId();
        });

        EntityManager first = emf.createEntityManager();
        EntityManager second = emf.createEntityManager();
        Long initialVersion;
        try {
            first.getTransaction().begin();
            second.getTransaction().begin();
            Category firstCopy = first.find(Category.class, id);
            Category secondCopy = second.find(Category.class, id);
            initialVersion = firstCopy.getVersion();
            assertThat(secondCopy.getVersion()).isEqualTo(initialVersion);

            firstCopy.setName(name + "-first");
            first.getTransaction().commit();

            secondCopy.setName(name + "-second");
            assertThatThrownBy(second::flush)
                .isInstanceOf(OptimisticLockException.class);
        } finally {
            if (second.getTransaction().isActive()) {
                second.getTransaction().rollback();
            }
            second.close();
            if (first.getTransaction().isActive()) {
                first.getTransaction().rollback();
            }
            first.close();
        }

        tx.executeWithoutResult(status -> {
            Category saved = em.find(Category.class, id);
            assertThat(saved.getName()).isEqualTo(name + "-first");
            assertThat(saved.getVersion()).isEqualTo(initialVersion + 1);
        });
    }
}
