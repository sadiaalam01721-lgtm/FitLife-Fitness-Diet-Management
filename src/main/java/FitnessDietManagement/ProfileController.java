
package FitnessDietManagement;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProfileController {

    private final UserRepository userRepository;

    public ProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {

        Integer userId = (Integer) session.getAttribute("loggedInUserId");

        if (userId == null) {
            return "redirect:/login";
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute User updatedUser,
                                HttpSession session) {

        Integer userId = (Integer) session.getAttribute("loggedInUserId");

        if (userId == null) {
            return "redirect:/login";
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        user.setFullName(updatedUser.getFullName());
        user.setEmail(updatedUser.getEmail());
        user.setAge(updatedUser.getAge());
        user.setGender(updatedUser.getGender());
        user.setPhone(updatedUser.getPhone());
        user.setFitnessLevel(updatedUser.getFitnessLevel());
        user.setWeight(updatedUser.getWeight());
        user.setHeight(updatedUser.getHeight());

        userRepository.save(user);

        session.setAttribute("loggedInUserName", user.getFullName());

        return "redirect:/profile";
    }
}

