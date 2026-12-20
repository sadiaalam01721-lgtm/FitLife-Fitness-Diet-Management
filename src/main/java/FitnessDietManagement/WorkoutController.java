
package FitnessDietManagement;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Controller
public class WorkoutController {

    private final WorkoutRepository workoutRepository;

    private final Set<String> allowedExercises = Set.of(
        "Walking",
        "Running",
        "Cycling",
        "Yoga",
        "Strength Training",
        "Stretching",
        "Swimming",
        "Dance"
    );

    public WorkoutController(WorkoutRepository workoutRepository) {
        this.workoutRepository = workoutRepository;
    }

    @GetMapping("/workouts")
    public String showWorkouts(HttpSession session, Model model) {

        Object id = session.getAttribute("loggedInUserId");

        if (id == null) {
            return "redirect:/login";
        }

        int userId = (Integer) id;

        model.addAttribute("workouts",
            workoutRepository.findByUserIdOrderByWorkoutDateDesc(userId));

        model.addAttribute("today", LocalDate.now());

        return "workouts";
    }

    @PostMapping("/workouts")
    public String addWorkout(
            @RequestParam(required = false) String exercise,
            @RequestParam(required = false) String customExercise,
            @RequestParam int duration,
            @RequestParam LocalDate workoutDate,
            @RequestParam String status,
            HttpSession session) {

        Object id = session.getAttribute("loggedInUserId");

        if (id == null) {
            return "redirect:/login";
        }

        int userId = (Integer) id;

        String selectedExercise = exercise;

        if ("Other".equals(exercise)) {
            selectedExercise = customExercise;
        } else if (exercise == null || !allowedExercises.contains(exercise)) {
            return "redirect:/workouts";
        }

        if (selectedExercise == null ||
            selectedExercise.trim().isEmpty() ||
            selectedExercise.trim().length() > 100 ||
            duration < 1 || duration > 600 ||
            workoutDate == null ||
            workoutDate.isAfter(LocalDate.now()) ||
            !Set.of("Planned", "Completed").contains(status)) {

            return "redirect:/workouts";
        }

        Workout workout = new Workout();

        workout.setUserId(userId);
        workout.setExercise(selectedExercise.trim());
        workout.setDuration(duration);
        workout.setWorkoutDate(workoutDate);
        workout.setStatus(status);

        workoutRepository.save(workout);

        return "redirect:/workouts";
    }

    @PostMapping("/workouts/delete/{id}")
    public String deleteWorkout(
            @PathVariable int id,
            HttpSession session) {

        Object userId = session.getAttribute("loggedInUserId");

        if (userId == null) {
            return "redirect:/login";
        }

        workoutRepository
            .findByWorkoutIdAndUserId(id, (Integer) userId)
            .ifPresent(workoutRepository::delete);

        return "redirect:/workouts";
    }
}

