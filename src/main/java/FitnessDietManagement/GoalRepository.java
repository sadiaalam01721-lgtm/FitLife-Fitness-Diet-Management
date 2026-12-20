
package FitnessDietManagement;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GoalRepository extends JpaRepository<Goal, Integer> {

    List<Goal> findByUserIdOrderByGoalIdDesc(int userId);

    Optional<Goal> findByGoalIdAndUserId(int goalId, int userId);

    boolean existsByUserIdAndGoalName(int userId, String goalName);
}
