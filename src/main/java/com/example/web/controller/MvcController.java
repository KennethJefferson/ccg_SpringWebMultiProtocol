package com.example.web.controller;

import com.example.web.client.DeclarativeUsersClient;
import com.example.web.model.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Spring MVC Controller for server-side rendered HTML views.
 *
 * Key Differences from @RestController:
 * - No @ResponseBody: Return value is treated as view name
 * - Uses Thymeleaf templates from src/main/resources/templates/
 * - Populates Model object for view data binding
 *
 * View Resolution Convention:
 * - Return "users" → templates/users.html
 * - Return "user-detail" → templates/user-detail.html
 */
@Controller
@RequestMapping("/users")
public class MvcController {

    private final DeclarativeUsersClient usersClient;

    public MvcController(DeclarativeUsersClient usersClient) {
        this.usersClient = usersClient;
    }

    /**
     * GET /users - Renders HTML page listing all users.
     *
     * @param model Spring MVC Model for view data
     * @return View name "users" (resolves to templates/users.html)
     */
    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", usersClient.users());
        model.addAttribute("title", "User Directory");
        return "users";
    }

    /**
     * GET /users/{id} - Renders HTML page for a single user.
     *
     * @param id User ID
     * @param model Spring MVC Model for view data
     * @return View name "user-detail"
     */
    @GetMapping("/{id}")
    public String userDetail(@PathVariable int id, Model model) {
        User user = usersClient.user(id);
        model.addAttribute("user", user);
        model.addAttribute("title", "User: " + user.name());
        return "user-detail";
    }

    /**
     * GET /users/about - Static about page.
     * Demonstrates simple view without dynamic data.
     *
     * @return View name "about"
     */
    @GetMapping("/about")
    public String about() {
        return "about";
    }
}
