
package FitnessDietManagement;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProgressController {

    private final WorkoutRepository workoutRepo;
    private final MealRepository mealRepo;

    public ProgressController(WorkoutRepository workoutRepo,
                              MealRepository mealRepo) {
        this.workoutRepo = workoutRepo;
        this.mealRepo = mealRepo;
    }

    @GetMapping("/progress")
    public String progress(HttpSession session, Model model) {

        Integer id = (Integer) session.getAttribute("loggedInUserId");

        if (id == null) return "redirect:/login";

        model.addAttribute("workouts",
            workoutRepo.findByUserIdOrderByWorkoutDateDesc(id).size());

        model.addAttribute("meals",
            mealRepo.findByUserIdOrderByMealDateDesc(id).size());

        return "progress";
    }
}

