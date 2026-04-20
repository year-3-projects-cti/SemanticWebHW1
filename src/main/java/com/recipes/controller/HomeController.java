package com.recipes.controller;

import com.recipes.service.XmlService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final XmlService xmlService;

    public HomeController(XmlService xmlService) {
        this.xmlService = xmlService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("recipeCount", xmlService.getAllRecipes().size());
        model.addAttribute("userCount", xmlService.getAllUsers().size());
        model.addAttribute("firstUser", xmlService.getFirstUser());
        return "index";
    }
}
