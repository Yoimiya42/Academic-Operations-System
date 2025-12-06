package uk.ac.ucl.comp0010.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import uk.ac.ucl.comp0010.model.User;

/**
 * Repository for the {@link User} entity.
 *
 * @author Fangming Luan, Tianyi
 */
public interface UserRepository extends JpaRepository<User, Long> {

  boolean existsByUsername(String username);

  Optional<User> findByUsername(String username);

  boolean existsByUsername(String username);
}
