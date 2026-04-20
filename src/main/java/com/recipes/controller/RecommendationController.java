package com.recipes.controller;

import com.recipes.model.User;
import com.recipes.service.XmlService;
import com.recipes.service.XPathQueryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/recommendations")
public class RecommendationController {

    private final XmlService xmlService;
    private final XPathQueryService xpathService;

    public RecommendationController(XmlService xmlService, XPathQueryService xpathService) {
        this.xmlService = xmlService;
        this.xpathService = xpathService;
    }

    // Task 6: recommend by cooking skill level (XQuery, first user)
    @GetMapping("/skill")
    public String bySkillLevel(Model model) {
        User firstUser = xmlService.getFirstUser();
        model.addAttribute("user", firstUser);
        if (firstUser != null) {
            model.addAttribute("recipes", xpathService.getRecipesBySkillLevel(firstUser.getCookingSkillLevel()));
        }
        return "recommendations/skill";
    }

    // Task 7: recommend by skill level AND preferred cuisine type (XQuery, first user)
    @GetMapping("/full")
    public String bySkillAndCuisine(Model model) {
        User firstUser = xmlService.getFirstUser();
        model.addAttribute("user", firstUser);
        if (firstUser != null) {
            model.addAttribute("recipes", xpathService.getRecipesBySkillLevelAndCuisine(
                firstUser.getCookingSkillLevel(),
                firstUser.getPreferredCuisineType()
            ));
        }
        return "recommendations/full";
    }
}
