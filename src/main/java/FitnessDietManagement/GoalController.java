
package FitnessDietManagement;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Set;

@Controller
public class GoalController {

    private final GoalRepository goalRepository;

    private final Set<String> allowedGoals = Set.of(
        "Healthy Weight Management",
        "Muscle & Strength",
        "General Fitness",
        "Improve Stamina",
        "Healthy Lifestyle",
        "Nutrition Planning"
    );

    public GoalController(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    @GetMapping("/goals")
    public String showGoals(HttpSession session, Model model) {

        Object id = session.getAttribute("loggedInUserId");

        if (id == null) {
            return "redirect:/login";
        }

        int userId = (Integer) id;

        model.addAttribute("goals",
            goalRepository.findByUserIdOrderByGoalIdDesc(userId));

        return "goals";
    }

    @PostMapping("/goals")
    public String addGoal(
            @RequestParam(name = "goalNames", required = false)
            List<String> goalNames,

            @RequestParam(name = "customGoal", required = false)
            String customGoal,

            HttpSession session) {

        Object id = session.getAttribute("loggedInUserId");

        if (id == null) {
            return "redirect:/login";
        }

        int userId = (Integer) id;

        if (goalNames != null) {
            for (String name : goalNames) {
                if (allowedGoals.contains(name)) {
                    saveGoal(userId, name);
                }
            }
        }

        if (customGoal != null) {
            String custom = customGoal.trim();

            if (!custom.isEmpty() && custom.length() <= 100) {
                saveGoal(userId, custom);
            }
        }

        return "redirect:/goals";
    }

    private void saveGoal(int userId, String name) {

        if (!goalRepository.existsByUserIdAndGoalName(userId, name)) {

            Goal goal = new Goal();
            goal.setUserId(userId);
            goal.setGoalName(name);

            goalRepository.save(goal);
        }
    }

    @PostMapping("/goals/delete/{id}")
    public String deleteGoal(
            @PathVariable int id,
            HttpSession session) {

        Object userId = session.getAttribute("loggedInUserId");

        if (userId == null) {
            return "redirect:/login";
        }

        goalRepository
            .findByGoalIdAndUserId(id, (Integer) userId)
            .ifPresent(goalRepository::delete);

        return "redirect:/goals";
    }
}
