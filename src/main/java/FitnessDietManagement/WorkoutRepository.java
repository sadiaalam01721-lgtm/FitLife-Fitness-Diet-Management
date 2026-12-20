
package FitnessDietManagement;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WorkoutRepository
        extends JpaRepository<Workout, Integer> {

    List<Workout> findByUserIdOrderByWorkoutDateDesc(int userId);

    Optional<Workout> findByWorkoutIdAndUserId(
        int workoutId, int userId
    );
}

