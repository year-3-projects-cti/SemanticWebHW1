package com.recipes.service;

import com.recipes.model.Recipe;
import net.sf.saxon.s9api.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Uses Saxon HE for XPath 2.0 queries (tasks 9, 10) and
 * XQuery 1.0 for recommendation queries (tasks 6, 7).
 */
@Service
public class XPathQueryService {

    private final Processor processor = new Processor(false);

    @Value("${data.recipes.path}")
    private String recipesPath;

    // --- XQuery-based recommendations (tasks 6 & 7) ---

    public List<Recipe> getRecipesBySkillLevel(String skillLevel) {
        String xquery =
            "declare variable $skill as xs:string external;\n" +
            "for $recipe in /recipes/recipe\n" +
            "where $recipe/difficultyLevel = $skill\n" +
            "return $recipe";
        return executeXQuery(xquery, Map.of("skill", skillLevel));
    }

    public List<Recipe> getRecipesBySkillLevelAndCuisine(String skillLevel, String cuisineType) {
        String xquery =
            "declare variable $skill as xs:string external;\n" +
            "declare variable $cuisine as xs:string external;\n" +
            "for $recipe in /recipes/recipe\n" +
            "where $recipe/difficultyLevel = $skill\n" +
            "  and $recipe/cuisineTypes/cuisineType = $cuisine\n" +
            "return $recipe";
        return executeXQuery(xquery, Map.of("skill", skillLevel, "cuisine", cuisineType));
    }

    // --- XPath-based queries (tasks 9 & 10) ---

    public Recipe getRecipeById(int id) {
        List<Recipe> results = executeXPath(
            "/recipes/recipe[@id = $recipeId]",
            Map.of("recipeId", String.valueOf(id))
        );
        return results.isEmpty() ? null : results.get(0);
    }

    public List<Recipe> getRecipesByCuisineType(String cuisineType) {
        return executeXPath(
            "/recipes/recipe[cuisineTypes/cuisineType = $cuisine]",
            Map.of("cuisine", cuisineType)
        );
    }

    // --- Internal execution helpers ---

    private List<Recipe> executeXQuery(String xquery, Map<String, String> params) {
        try {
            XdmNode doc = loadDocument();
            XQueryCompiler compiler = processor.newXQueryCompiler();
            XQueryExecutable exec = compiler.compile(xquery);
            XQueryEvaluator eval = exec.load();
            eval.setContextItem(doc);
            for (Map.Entry<String, String> e : params.entrySet()) {
                eval.setExternalVariable(new QName(e.getKey()), new XdmAtomicValue(e.getValue()));
            }
            return xdmToRecipes(eval.evaluate());
        } catch (Exception e) {
            throw new RuntimeException("XQuery execution failed: " + e.getMessage(), e);
        }
    }

    private List<Recipe> executeXPath(String expression, Map<String, String> params) {
        try {
            XdmNode doc = loadDocument();
            XPathCompiler compiler = processor.newXPathCompiler();
            for (String varName : params.keySet()) {
                compiler.declareVariable(new QName(varName));
            }
            XPathExecutable exec = compiler.compile(expression);
            XPathSelector selector = exec.load();
            selector.setContextItem(doc);
            for (Map.Entry<String, String> e : params.entrySet()) {
                selector.setVariable(new QName(e.getKey()), new XdmAtomicValue(e.getValue()));
            }
            return xdmToRecipes(selector.evaluate());
        } catch (Exception e) {
            throw new RuntimeException("XPath execution failed: " + e.getMessage(), e);
        }
    }

    private XdmNode loadDocument() throws SaxonApiException {
        return processor.newDocumentBuilder().build(new File(recipesPath));
    }

    private List<Recipe> xdmToRecipes(XdmValue result) {
        List<Recipe> recipes = new ArrayList<>();
        for (XdmItem item : result) {
            if (item instanceof XdmNode node) {
                Recipe r = parseNode(node);
                if (r != null) recipes.add(r);
            }
        }
        return recipes;
    }

    private Recipe parseNode(XdmNode node) {
        try {
            String idStr = node.attribute("id");
            if (idStr == null || idStr.isBlank()) return null;

            XPathCompiler xp = processor.newXPathCompiler();
            Recipe recipe = new Recipe();
            recipe.setId(Integer.parseInt(idStr.trim()));
            recipe.setTitle(eval(xp, "title", node));
            recipe.setCuisineType1(eval(xp, "cuisineTypes/cuisineType[1]", node));
            recipe.setCuisineType2(eval(xp, "cuisineTypes/cuisineType[2]", node));
            recipe.setDifficultyLevel(eval(xp, "difficultyLevel", node));
            return recipe;
        } catch (Exception e) {
            return null;
        }
    }

    private String eval(XPathCompiler xp, String expression, XdmNode context) {
        try {
            XdmValue v = xp.evaluate(expression, context);
            return v.size() > 0 ? v.itemAt(0).getStringValue() : "";
        } catch (Exception e) {
            return "";
        }
    }
}
