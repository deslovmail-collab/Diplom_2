package api.models;

import java.util.List;

public class Order {
    private List<String> ingredients;

    public Order() {}

    public Order(List<String> ingredients) {
        this.ingredients = ingredients;
    }

    // Getters and Setters
    public List<String> getIngredients() { return ingredients; }
    public void setIngredients(List<String> ingredients) { this.ingredients = ingredients; }
}