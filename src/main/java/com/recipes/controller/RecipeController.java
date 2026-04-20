package com.recipes.controller;

import com.recipes.model.Recipe;
import com.recipes.model.User;
import com.recipes.service.XmlService;
import com.recipes.service.XPathQueryService;
import com.recipes.service.XslTransformService;
import com.recipes.util.Constants;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/recipes")
public class RecipeController {

    private final XmlService xmlService;
    private final XPathQueryService xpathService;
    private final XslTransformService xslService;

    public RecipeController(XmlService xmlService, XPathQueryService xpathService, XslTransformService xslService) {
        this.xmlService = xmlService;
        this.xpathService = xpathService;
        this.xslService = xslService;
    }

    // Task 3: list all recipes
    @GetMapping
    public String listRecipes(Model model) {
        model.addAttribute("recipes", xmlService.getAllRecipes());
        return "recipes/list";
    }

    // Task 4: add recipe form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("recipe", new Recipe());
        model.addAttribute("cuisineTypes", Constants.CUISINE_TYPES);
        model.addAttribute("difficultyLevels", Constants.DIFFICULTY_LEVELS);
        return "recipes/add";
    }

    @PostMapping("/add")
    public String addRecipe(@ModelAttribute Recipe recipe, Model model, RedirectAttributes redirectAttrs) {
        List<String> errors = validateRecipe(recipe);
        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("recipe", recipe);
            model.addAttribute("cuisineTypes", Constants.CUISINE_TYPES);
            model.addAttribute("difficultyLevels", Constants.DIFFICULTY_LEVELS);
            return "recipes/add";
        }
        xmlService.addRecipe(recipe);
        redirectAttrs.addFlashAttribute("success", "Recipe \"" + recipe.getTitle() + "\" added successfully!");
        return "redirect:/recipes";
    }

    // Task 9: recipe detail using XPath
    @GetMapping("/{id}")
    public String recipeDetail(@PathVariable int id, Model model) {
        Recipe recipe = xpathService.getRecipeById(id);
        if (recipe == null) return "redirect:/recipes";
        model.addAttribute("recipe", recipe);
        return "recipes/detail";
    }

    // Task 10: filter by cuisine type using XPath
    @GetMapping("/by-cuisine")
    public String byCuisine(@RequestParam(required = false) String cuisineType, Model model) {
        model.addAttribute("cuisineTypes", Constants.CUISINE_TYPES);
        if (cuisineType != null && !cuisineType.isBlank()) {
            model.addAttribute("recipes", xpathService.getRecipesByCuisineType(cuisineType));
            model.addAttribute("selectedCuisine", cuisineType);
        }
        return "recipes/by-cuisine";
    }

    // Task 8: XSL display with user selection
    @GetMapping("/display")
    public String displayWithXsl(@RequestParam(required = false) Integer userId, Model model) {
        List<User> users = xmlService.getAllUsers();
        model.addAttribute("users", users);

        if (userId != null) {
            User selectedUser = users.stream()
                .filter(u -> u.getId() == userId)
                .findFirst()
                .orElse(null);

            if (selectedUser != null) {
                String html = xslService.transformRecipes(xmlService.getRecipesPath(), selectedUser.getCookingSkillLevel());
                model.addAttribute("transformedHtml", html);
                model.addAttribute("selectedUser", selectedUser);
            }
        }
        return "recipes/display";
    }

    private List<String> validateRecipe(Recipe recipe) {
        List<String> errors = new ArrayList<>();
        List<String> validCuisines = Arrays.asList(Constants.CUISINE_TYPES);
        List<String> validLevels = Arrays.asList(Constants.DIFFICULTY_LEVELS);

        if (recipe.getTitle() == null || recipe.getTitle().isBlank()) {
            errors.add("Title is required.");
        }
        if (recipe.getCuisineType1() == null || !validCuisines.contains(recipe.getCuisineType1())) {
            errors.add("First cuisine type is invalid.");
        }
        if (recipe.getCuisineType2() == null || !validCuisines.contains(recipe.getCuisineType2())) {
            errors.add("Second cuisine type is invalid.");
        }
        if (recipe.getCuisineType1() != null && recipe.getCuisineType1().equals(recipe.getCuisineType2())) {
            errors.add("The two cuisine types must be different.");
        }
        if (recipe.getDifficultyLevel() == null || !validLevels.contains(recipe.getDifficultyLevel())) {
            errors.add("Difficulty level is invalid.");
        }
        return errors;
    }
}
