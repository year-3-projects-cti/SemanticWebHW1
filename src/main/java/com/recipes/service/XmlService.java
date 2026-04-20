package com.recipes.service;

import com.recipes.model.Recipe;
import com.recipes.model.User;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class XmlService {

    @Value("${data.recipes.path}")
    private String recipesPath;

    @Value("${data.users.path}")
    private String usersPath;

    @PostConstruct
    public void init() throws IOException {
        File dataDir = new File("data");
        if (!dataDir.exists()) dataDir.mkdirs();

        File recipesFile = new File(recipesPath);
        if (!recipesFile.exists()) {
            Files.writeString(Path.of(recipesPath),
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<recipes>\n</recipes>");
        }

        File usersFile = new File(usersPath);
        if (!usersFile.exists()) {
            Files.writeString(Path.of(usersPath),
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<users>\n" +
                "    <user id=\"1\">\n" +
                "        <name>John</name>\n" +
                "        <surname>Doe</surname>\n" +
                "        <cookingSkillLevel>Beginner</cookingSkillLevel>\n" +
                "        <preferredCuisineType>Italian</preferredCuisineType>\n" +
                "    </user>\n" +
                "</users>");
        }
    }

    // ---- Recipes ----

    public Document getRecipesDocument() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            return builder.parse(new File(recipesPath));
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse recipes XML", e);
        }
    }

    public String getRecipesPath() {
        return recipesPath;
    }

    public List<Recipe> getAllRecipes() {
        try {
            Document doc = getRecipesDocument();
            NodeList nodes = doc.getElementsByTagName("recipe");
            List<Recipe> recipes = new ArrayList<>();
            for (int i = 0; i < nodes.getLength(); i++) {
                recipes.add(nodeToRecipe((Element) nodes.item(i)));
            }
            return recipes;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void addRecipe(Recipe recipe) {
        Document doc = getRecipesDocument();
        int newId = nextId(doc, "recipe");
        recipe.setId(newId);

        Element recipeEl = doc.createElement("recipe");
        recipeEl.setAttribute("id", String.valueOf(newId));
        appendText(doc, recipeEl, "title", recipe.getTitle());

        Element cuisineTypesEl = doc.createElement("cuisineTypes");
        appendText(doc, cuisineTypesEl, "cuisineType", recipe.getCuisineType1());
        appendText(doc, cuisineTypesEl, "cuisineType", recipe.getCuisineType2());
        recipeEl.appendChild(cuisineTypesEl);

        appendText(doc, recipeEl, "difficultyLevel", recipe.getDifficultyLevel());
        doc.getDocumentElement().appendChild(recipeEl);
        save(doc, recipesPath);
    }

    public void saveRecipesFromList(List<Recipe> recipes) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("recipes");
            doc.appendChild(root);

            for (Recipe r : recipes) {
                Element recipeEl = doc.createElement("recipe");
                recipeEl.setAttribute("id", String.valueOf(r.getId()));
                appendText(doc, recipeEl, "title", r.getTitle());

                Element cuisineTypesEl = doc.createElement("cuisineTypes");
                appendText(doc, cuisineTypesEl, "cuisineType", r.getCuisineType1());
                appendText(doc, cuisineTypesEl, "cuisineType", r.getCuisineType2());
                recipeEl.appendChild(cuisineTypesEl);

                appendText(doc, recipeEl, "difficultyLevel", r.getDifficultyLevel());
                root.appendChild(recipeEl);
            }
            save(doc, recipesPath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save recipes list", e);
        }
    }

    // ---- Users ----

    public Document getUsersDocument() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            return builder.parse(new File(usersPath));
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse users XML", e);
        }
    }

    public List<User> getAllUsers() {
        Document doc = getUsersDocument();
        NodeList nodes = doc.getElementsByTagName("user");
        List<User> users = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            users.add(nodeToUser((Element) nodes.item(i)));
        }
        return users;
    }

    public User getFirstUser() {
        List<User> users = getAllUsers();
        return users.isEmpty() ? null : users.get(0);
    }

    public void addUser(User user) {
        Document doc = getUsersDocument();
        int newId = nextId(doc, "user");
        user.setId(newId);

        Element userEl = doc.createElement("user");
        userEl.setAttribute("id", String.valueOf(newId));
        appendText(doc, userEl, "name", user.getName());
        appendText(doc, userEl, "surname", user.getSurname());
        appendText(doc, userEl, "cookingSkillLevel", user.getCookingSkillLevel());
        appendText(doc, userEl, "preferredCuisineType", user.getPreferredCuisineType());
        doc.getDocumentElement().appendChild(userEl);
        save(doc, usersPath);
    }

    // ---- Helpers ----

    private Recipe nodeToRecipe(Element el) {
        Recipe recipe = new Recipe();
        recipe.setId(Integer.parseInt(el.getAttribute("id")));
        recipe.setTitle(child(el, "title"));
        NodeList ct = el.getElementsByTagName("cuisineType");
        if (ct.getLength() >= 1) recipe.setCuisineType1(ct.item(0).getTextContent().trim());
        if (ct.getLength() >= 2) recipe.setCuisineType2(ct.item(1).getTextContent().trim());
        recipe.setDifficultyLevel(child(el, "difficultyLevel"));
        return recipe;
    }

    private User nodeToUser(Element el) {
        User user = new User();
        user.setId(Integer.parseInt(el.getAttribute("id")));
        user.setName(child(el, "name"));
        user.setSurname(child(el, "surname"));
        user.setCookingSkillLevel(child(el, "cookingSkillLevel"));
        user.setPreferredCuisineType(child(el, "preferredCuisineType"));
        return user;
    }

    private String child(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        return nl.getLength() > 0 ? nl.item(0).getTextContent().trim() : "";
    }

    private void appendText(Document doc, Element parent, String tag, String text) {
        Element el = doc.createElement(tag);
        el.setTextContent(text);
        parent.appendChild(el);
    }

    private int nextId(Document doc, String tagName) {
        NodeList nodes = doc.getElementsByTagName(tagName);
        int max = 0;
        for (int i = 0; i < nodes.getLength(); i++) {
            try {
                int id = Integer.parseInt(((Element) nodes.item(i)).getAttribute("id"));
                if (id > max) max = id;
            } catch (NumberFormatException ignored) {}
        }
        return max + 1;
    }

    private void save(Document doc, String path) {
        try {
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            transformer.transform(new DOMSource(doc), new StreamResult(new File(path)));
        } catch (Exception e) {
            throw new RuntimeException("Failed to save XML to " + path, e);
        }
    }
}
