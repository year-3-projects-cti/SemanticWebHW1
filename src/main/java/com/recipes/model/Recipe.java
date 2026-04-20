package com.recipes.model;

public class Recipe {

    private int id;
    private String title;
    private String cuisineType1;
    private String cuisineType2;
    private String difficultyLevel;

    public Recipe() {}

    public Recipe(int id, String title, String cuisineType1, String cuisineType2, String difficultyLevel) {
        this.id = id;
        this.title = title;
        this.cuisineType1 = cuisineType1;
        this.cuisineType2 = cuisineType2;
        this.difficultyLevel = difficultyLevel;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCuisineType1() { return cuisineType1; }
    public void setCuisineType1(String cuisineType1) { this.cuisineType1 = cuisineType1; }

    public String getCuisineType2() { return cuisineType2; }
    public void setCuisineType2(String cuisineType2) { this.cuisineType2 = cuisineType2; }

    public String getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(String difficultyLevel) { this.difficultyLevel = difficultyLevel; }
}
