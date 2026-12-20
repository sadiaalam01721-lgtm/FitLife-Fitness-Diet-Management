
package FitnessDietManagement;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final GoalRepository goalRepository;
    private final WorkoutRepository workoutRepository;
    private final MealRepository mealRepository;
    private final MealFoodRepository foodRepository;

    public DashboardController(
            UserRepository userRepository,
            GoalRepository goalRepository,
            WorkoutRepository workoutRepository,
            MealRepository mealRepository,
            MealFoodRepository foodRepository) {

        this.userRepository = userRepository;
        this.goalRepository = goalRepository;
        this.workoutRepository = workoutRepository;
        this.mealRepository = mealRepository;
        this.foodRepository = foodRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        Integer userId =
                (Integer) session.getAttribute("loggedInUserId");

        if (userId == null) {
            return "redirect:/login";
        }

        // Personal Information
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);

        // Fitness Goals
        model.addAttribute("goals",
                goalRepository.findByUserIdOrderByGoalIdDesc(userId));

        // Workout Details
        List<Workout> workouts =
                workoutRepository.findByUserIdOrderByWorkoutDateDesc(userId);

        model.addAttribute("workouts", workouts);

        // Meal Details
        List<Meal> meals =
                mealRepository.findByUserIdOrderByMealDateDesc(userId);

        for (Meal meal : meals) {

            List<MealFood> foods =
                    foodRepository.findByMealId(meal.getMealId());

            if (!foods.isEmpty()) {
                meal.setFoodName(foods.get(0).getFoodName());
                meal.setQuantity(foods.get(0).getQuantity());
                meal.setCalories(foods.get(0).getCalories());
            }
        }

        model.addAttribute("meals", meals);

        // Meal Suggestions
        List<MealSuggestion> suggestions = new ArrayList<>();

        addFood(suggestions, "Breakfast", "Oats", 150);
        addFood(suggestions, "Breakfast", "Egg", 78);
        addFood(suggestions, "Breakfast", "Banana", 105);

        addFood(suggestions, "Lunch", "Rice", 130);
        addFood(suggestions, "Lunch", "Fish", 120);
        addFood(suggestions, "Lunch", "Dal", 115);

        addFood(suggestions, "Dinner", "Roti", 100);
        addFood(suggestions, "Dinner", "Chicken", 165);
        addFood(suggestions, "Dinner", "Vegetables", 50);

        model.addAttribute("suggestions", suggestions);

        // Progress
        model.addAttribute("totalWorkouts", workouts.size());
        model.addAttribute("totalMeals", meals.size());

        return "dashboard";
    }

    private void addFood(List<MealSuggestion> list,
                         String type, String name, double calories) {

        MealSuggestion food = new MealSuggestion();
        food.setMealType(type);
        food.setFoodName(name);
        food.setCalories(calories);

        list.add(food);
    }
}
