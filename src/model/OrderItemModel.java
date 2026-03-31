package model;

public class OrderItemModel {
    private final int id;
    private final String customerUsername;
    private final String tableNumber;
    private final String foodName;
    private final int quantity;
    private final double unitPrice;
    private final String status;
    private final String createdAt;

    public OrderItemModel(int id, String customerUsername, String tableNumber, String foodName,
                          int quantity, double unitPrice, String status, String createdAt) {
        this.id = id;
        this.customerUsername = customerUsername;
        this.tableNumber = tableNumber;
        this.foodName = foodName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public String getCustomerUsername() {
        return customerUsername;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public String getFoodName() {
        return foodName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
