
package FitnessDietManagement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MealSuggestionRepository
        extends JpaRepository<MealSuggestion, Integer> {

    List<MealSuggestion> findByMealType(String mealType);
}

