package dao;

import model.TableModel;
import utils.DataConnect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TableDAO {
    public List<TableModel> findAllTables() {
        return queryTables("SELECT id, table_number, status FROM restaurant_tables ORDER BY id", null);
    }

    public List<TableModel> findEmptyTables() {
        return queryTables("SELECT id, table_number, status FROM restaurant_tables WHERE status = 'EMPTY' ORDER BY id", null);
    }

    public List<TableModel> searchTables(String keyword) {
        return queryTables("SELECT id, table_number, status FROM restaurant_tables WHERE LOWER(table_number) LIKE ? ORDER BY id",
                "%" + keyword.trim().toLowerCase() + "%");
    }

    public TableModel findById(int id) {
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement("SELECT id, table_number, status FROM restaurant_tables WHERE id = ?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new TableModel(rs.getInt("id"), rs.getString("table_number"), rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addTable(String tableNumber, String status) {
        return executeUpdate("INSERT INTO restaurant_tables(table_number, status) VALUES (?, ?)",
                tableNumber.trim(), status.trim().toUpperCase());
    }

    public boolean updateTable(int id, String tableNumber, String status) {
        return executeUpdate("UPDATE restaurant_tables SET table_number = ?, status = ? WHERE id = ?",
                tableNumber.trim(), status.trim().toUpperCase(), id);
    }

    public boolean deleteTable(int id) {
        return executeUpdate("DELETE FROM restaurant_tables WHERE id = ?", id);
    }

    public boolean markOccupied(int id) {
        return executeUpdate("UPDATE restaurant_tables SET status = 'OCCUPIED' WHERE id = ?", id);
    }

    public boolean markEmpty(int id) {
        return executeUpdate("UPDATE restaurant_tables SET status = 'EMPTY' WHERE id = ?", id);
    }

    public int countEmptyTables() {
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) AS total FROM restaurant_tables WHERE status = 'EMPTY'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("total") : 0;
        } catch (SQLException e) {
            return 0;
        }
    }

    public String findTableNumberById(int id) {
        TableModel table = findById(id);
        return table == null ? null : table.getTableNumber();
    }

    private List<TableModel> queryTables(String sql, String param) {
        List<TableModel> tables = new ArrayList<TableModel>();
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tables.add(new TableModel(rs.getInt("id"), rs.getString("table_number"), rs.getString("status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tables;
    }

    private boolean executeUpdate(String sql, Object... params) {
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}
