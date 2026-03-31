package model;

public class BillInfo {
    private final int tableId;
    private final String tableNumber;
    private final double amount;

    public BillInfo(int tableId, String tableNumber, double amount) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.amount = amount;
    }

    public int getTableId() {
        return tableId;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public double getAmount() {
        return amount;
    }
}
