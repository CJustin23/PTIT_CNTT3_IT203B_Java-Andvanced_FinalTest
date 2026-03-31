package model;

public class FoodModel {
    private final int id;
    private final String name;
    private final double price;
    private final int quantity;
    private final String categoryName;

    public FoodModel(int id, String name, double price, int quantity, String categoryName) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.categoryName = categoryName;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getCategoryName() {
        return categoryName;
    }
}
