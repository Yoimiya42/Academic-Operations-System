package uk.ac.ucl.comp0010.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import uk.ac.ucl.comp0010.model.Grade;

/**
 * Repository for {@link Grade} entity.
 *
 * @author Fangming Luan
 */

public interface GradeRepository extends JpaRepository<Grade, Long> {

  Optional<Grade> findByStudentIdAndModuleCode(@Param("studentId") Long studentId,
      @Param("moduleCode") String moduleCode);

  List<Grade> findAllByStudentId(@Param("studentId") Long studentId);

  List<Grade> findAllByModuleCode(@Param("moduleCode") String moduleCode);

  boolean existsByStudentIdAndModuleCode(@Param("studentId") Long studentId,
      @Param("moduleCode") String moduleCode);

  List<Grade> findAllByStudentUserName(String userName);
}
