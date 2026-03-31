package model;

public class TableModel {
    private final int id;
    private final String tableNumber;
    private final String status;

    public TableModel(int id, String tableNumber, String status) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public String getStatus() {
        return status;
    }
}
