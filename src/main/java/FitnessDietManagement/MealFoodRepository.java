
package FitnessDietManagement;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MealFoodRepository extends JpaRepository<MealFood, Integer> {

    List<MealFood> findByMealId(int mealId);

}

