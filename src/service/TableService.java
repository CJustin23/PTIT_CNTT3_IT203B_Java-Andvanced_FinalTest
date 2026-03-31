package service;

import dao.TableDAO;

public class TableService extends BaseDisplayService {
    private final TableDAO tableDAO = new TableDAO();

    public void showTables() {
        printTables(tableDAO.findAllTables(), "DANH SACH BAN AN");
    }

    public void showEmptyTables() {
        printTables(tableDAO.findEmptyTables(), "DANH SACH BAN TRONG");
    }

    public boolean hasEmptyTables() {
        return tableDAO.countEmptyTables() > 0;
    }

    public int countEmptyTables() {
        return tableDAO.countEmptyTables();
    }

    public void searchTable(String keyword) {
        printTables(tableDAO.searchTables(keyword), "KET QUA TIM BAN");
    }

    public String getTableSummary(int id) {
        return toTableSummary(tableDAO.findById(id));
    }

    public boolean tableExists(int id) {
        return tableDAO.findById(id) != null;
    }

    public boolean isEmptyTable(int id) {
        return tableDAO.findById(id) != null
                && "EMPTY".equalsIgnoreCase(tableDAO.findById(id).getStatus());
    }

    public boolean addTable(String tableNumber, String status) {
        return isValidText(tableNumber, 2, 30)
                && isValidTableStatus(status)
                && tableDAO.addTable(tableNumber, status);
    }

    public boolean updateTable(int id, String tableNumber, String status) {
        return tableDAO.findById(id) != null
                && isValidText(tableNumber, 2, 30)
                && isValidTableStatus(status)
                && tableDAO.updateTable(id, tableNumber, status);
    }

    public boolean deleteTable(int id) {
        return tableDAO.findById(id) != null && tableDAO.deleteTable(id);
    }

    private boolean isValidText(String value, int min, int max) {
        return value != null && !value.trim().isEmpty()
                && value.trim().length() >= min
                && value.trim().length() <= max;
    }

    private boolean isValidTableStatus(String status) {
        if (status == null) {
            return false;
        }
        String normalized = status.trim().toUpperCase();
        return "EMPTY".equals(normalized)
                || "OCCUPIED".equals(normalized)
                || "RESERVED".equals(normalized);
    }
}
