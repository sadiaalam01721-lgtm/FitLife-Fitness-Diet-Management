
package FitnessDietManagement;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

@Controller
public class MealController {

    private final MealRepository mealRepository;
    private final MealFoodRepository foodRepository;

    public MealController(MealRepository mealRepository,
                          MealFoodRepository foodRepository) {
        this.mealRepository = mealRepository;
        this.foodRepository = foodRepository;
    }

    @GetMapping("/meals")
    public String showMeals(HttpSession session, Model model) {

        Integer userId = (Integer) session.getAttribute("loggedInUserId");

        if (userId == null) {
            return "redirect:/login";
        }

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

        // Automatic food suggestions
        List<MealSuggestion> suggestions = new ArrayList<>();

        addFood(suggestions, "Breakfast", "Oats", 150);
        addFood(suggestions, "Breakfast", "Egg", 78);
        addFood(suggestions, "Breakfast", "Banana", 105);
        addFood(suggestions, "Breakfast", "Milk", 150);

        addFood(suggestions, "Lunch", "Rice", 130);
        addFood(suggestions, "Lunch", "Fish", 120);
        addFood(suggestions, "Lunch", "Dal", 115);
        addFood(suggestions, "Lunch", "Vegetables", 50);

        addFood(suggestions, "Dinner", "Roti", 100);
        addFood(suggestions, "Dinner", "Chicken", 165);
        addFood(suggestions, "Dinner", "Fish", 120);
        addFood(suggestions, "Dinner", "Vegetables", 50);

        model.addAttribute("suggestions", suggestions);

        return "meals";
    }

    private void addFood(List<MealSuggestion> list,
                         String type,
                         String name,
                         double calories) {

        MealSuggestion food = new MealSuggestion();

        food.setMealType(type);
        food.setFoodName(name);
        food.setCalories(calories);

        list.add(food);
    }

    @PostMapping("/meals")
    public String addMeal(
            @RequestParam String mealType,
            @RequestParam String foodName,
            @RequestParam double quantity,
            @RequestParam(required = false, defaultValue = "0") double calories,
            @RequestParam LocalDate mealDate,
            @RequestParam java.time.LocalTime mealTime,
            @RequestParam String status,
            HttpSession session) {

        Integer userId = (Integer) session.getAttribute("loggedInUserId");

        if (userId == null) {
            return "redirect:/login";
        }

        if (foodName.trim().isEmpty() || foodName.length() > 100
                || quantity <= 0 || calories < 0
                || mealDate == null || mealDate.isAfter(LocalDate.now())
                || !mealType.matches("Breakfast|Lunch|Dinner|Snack")
                || !status.matches("Planned|Completed")) {
            return "redirect:/meals";
        }

        Meal meal = new Meal();

        meal.setUserId(userId);
        meal.setMealType(mealType);
        meal.setMealDate(mealDate);
        meal.setMealTime(mealTime);
        meal.setStatus(status);
        meal.setCalories(calories);

        mealRepository.save(meal);

        MealFood food = new MealFood();

        food.setMealId(meal.getMealId());
        food.setFoodName(foodName.trim());
        food.setQuantity(quantity);
        food.setCalories(calories);

        foodRepository.save(food);

        return "redirect:/meals";
    }

    @PostMapping("/meals/delete/{id}")
    public String deleteMeal(@PathVariable int id,
                             HttpSession session) {

        Integer userId = (Integer) session.getAttribute("loggedInUserId");

        if (userId == null) {
            return "redirect:/login";
        }

        mealRepository.findById(id).ifPresent(meal -> {

            if (meal.getUserId() == userId) {

                List<MealFood> foods =
                        foodRepository.findByMealId(id);

                foodRepository.deleteAll(foods);
                mealRepository.delete(meal);
            }
        });

        return "redirect:/meals";
    }
}
