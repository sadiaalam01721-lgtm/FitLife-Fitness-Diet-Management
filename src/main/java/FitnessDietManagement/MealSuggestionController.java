
package FitnessDietManagement;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class MealSuggestionController {

    private final MealSuggestionRepository repository;

    public MealSuggestionController(
            MealSuggestionRepository repository) {
        this.repository = repository;
    }

    // User suggestion দেখতে পারবে
    @GetMapping("/suggestions")
    public String showSuggestions(Model model) {
        model.addAttribute("suggestions",
                repository.findAll());

        return "suggestions";
    }

    // Admin page
    @GetMapping("/admin/suggestions")
    public String adminPage(Model model) {
        model.addAttribute("suggestion",
                new MealSuggestion());

        model.addAttribute("suggestions",
                repository.findAll());

        return "admin-suggestions";
    }

    // Save suggestion
    @PostMapping("/admin/suggestions")
    public String addSuggestion(
            @ModelAttribute MealSuggestion suggestion) {

        repository.save(suggestion);

        return "redirect:/admin/suggestions";
    }
}
