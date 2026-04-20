package com.recipes.service;

import com.recipes.model.Recipe;
import com.recipes.util.Constants;
import jakarta.annotation.PostConstruct;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class ScraperService {

    private static final Logger log = LoggerFactory.getLogger(ScraperService.class);
    private static final Random RANDOM = new Random();

    private final XmlService xmlService;

    public ScraperService(XmlService xmlService) {
        this.xmlService = xmlService;
    }

    @PostConstruct
    public void initializeRecipes() {
        if (xmlService.getAllRecipes().size() >= 20) {
            log.info("Recipes already populated, skipping scrape.");
            return;
        }

        log.info("Scraping recipes from BBC Good Food...");
        List<String> titles = scrapeRecipeTitles();

        if (titles.size() < 20) {
            log.warn("Only scraped {} titles, filling up with fallback data.", titles.size());
            List<String> fallback = getFallbackTitles();
            for (String t : fallback) {
                if (!titles.contains(t)) titles.add(t);
                if (titles.size() >= 25) break;
            }
        }

        List<Recipe> recipes = new ArrayList<>();
        for (int i = 0; i < titles.size(); i++) {
            recipes.add(buildRecipe(i + 1, titles.get(i)));
        }
        xmlService.saveRecipesFromList(recipes);
        log.info("Saved {} recipes.", recipes.size());
    }

    private List<String> scrapeRecipeTitles() {
        try {
            Document doc = Jsoup.connect("https://www.bbcgoodfood.com/recipes/collection/budget-autumn")
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
                .referrer("https://www.google.com")
                .timeout(15000)
                .get();

            String[] selectors = {
                "h2.card__title",
                ".card__title",
                "[class*='card__title']",
                "h2[class*='heading']",
                ".standard-card-new__title"
            };

            for (String selector : selectors) {
                Elements elements = doc.select(selector);
                if (elements.size() >= 5) {
                    List<String> titles = elements.stream()
                        .map(e -> e.text().trim())
                        .filter(t -> !t.isEmpty() && t.length() > 3)
                        .distinct()
                        .limit(25)
                        .collect(Collectors.toList());
                    if (titles.size() >= 5) {
                        log.info("Scraped {} recipes using selector '{}'", titles.size(), selector);
                        return titles;
                    }
                }
            }

            // pick all h2/h3 that look like recipe titles
            Elements headings = doc.select("h2, h3");
            List<String> titles = headings.stream()
                .map(e -> e.text().trim())
                .filter(t -> t.length() > 5 && t.length() < 100)
                .distinct()
                .limit(25)
                .collect(Collectors.toList());
            log.info("Scraped {} recipes using generic heading selector", titles.size());
            return titles;

        } catch (Exception e) {
            log.error("Scraping failed: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    private Recipe buildRecipe(int id, String title) {
        int idx1 = RANDOM.nextInt(Constants.CUISINE_TYPES.length);
        int idx2;
        do { idx2 = RANDOM.nextInt(Constants.CUISINE_TYPES.length); } while (idx2 == idx1);

        return new Recipe(
            id, title,
            Constants.CUISINE_TYPES[idx1],
            Constants.CUISINE_TYPES[idx2],
            Constants.DIFFICULTY_LEVELS[RANDOM.nextInt(Constants.DIFFICULTY_LEVELS.length)]
        );
    }

    private List<String> getFallbackTitles() {
        return List.of(
            "Classic Spaghetti Bolognese", "Chicken Tikka Masala", "Beef Tacos",
            "Vegetable Stir Fry", "Mushroom Risotto", "Greek Salad with Grilled Chicken",
            "French Onion Soup", "Pad Thai Noodles", "Shakshuka",
            "BBQ Pulled Pork", "Avocado Toast with Poached Eggs", "Lamb Curry",
            "Caesar Salad", "Margherita Pizza", "Butter Chicken",
            "Fish and Chips", "Ramen Noodle Soup", "Beef Wellington",
            "Moussaka", "Seafood Paella", "Tom Yum Soup",
            "Falafel Wraps", "Pesto Pasta", "Korean Bibimbap",
            "Shakshuka with Feta Cheese"
        );
    }
}
