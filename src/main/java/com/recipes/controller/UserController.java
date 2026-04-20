package com.recipes.controller;

import com.recipes.model.User;
import com.recipes.service.XmlService;
import com.recipes.util.Constants;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/users")
public class UserController {

    private final XmlService xmlService;

    public UserController(XmlService xmlService) {
        this.xmlService = xmlService;
    }

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", xmlService.getAllUsers());
        return "users/list";
    }

    // Task 5: add user form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("skillLevels", Constants.DIFFICULTY_LEVELS);
        model.addAttribute("cuisineTypes", Constants.CUISINE_TYPES);
        return "users/add";
    }

    @PostMapping("/add")
    public String addUser(@ModelAttribute User user, Model model, RedirectAttributes redirectAttrs) {
        List<String> errors = validateUser(user);
        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("user", user);
            model.addAttribute("skillLevels", Constants.DIFFICULTY_LEVELS);
            model.addAttribute("cuisineTypes", Constants.CUISINE_TYPES);
            return "users/add";
        }
        xmlService.addUser(user);
        redirectAttrs.addFlashAttribute("success", "User " + user.getName() + " " + user.getSurname() + " added successfully!");
        return "redirect:/users";
    }

    private List<String> validateUser(User user) {
        List<String> errors = new ArrayList<>();
        List<String> validLevels = Arrays.asList(Constants.DIFFICULTY_LEVELS);
        List<String> validCuisines = Arrays.asList(Constants.CUISINE_TYPES);

        if (user.getName() == null || user.getName().isBlank()) errors.add("Name is required.");
        if (user.getSurname() == null || user.getSurname().isBlank()) errors.add("Surname is required.");
        if (user.getCookingSkillLevel() == null || !validLevels.contains(user.getCookingSkillLevel())) {
            errors.add("Cooking skill level is invalid.");
        }
        if (user.getPreferredCuisineType() == null || !validCuisines.contains(user.getPreferredCuisineType())) {
            errors.add("Preferred cuisine type is invalid.");
        }
        return errors;
    }
}
