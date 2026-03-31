package dao;

import model.FoodModel;
import utils.DataConnect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FoodDAO {
    public List<FoodModel> findAllFoods() {
        String sql = "SELECT f.id, f.name, f.price, f.quantity, c.name AS category_name "
                + "FROM foods f JOIN categories c ON f.category_id = c.id "
                + "WHERE f.is_active = 1 ORDER BY f.id";
        return queryFoods(sql, null);
    }

    public List<FoodModel> searchFoods(String keyword) {
        String sql = "SELECT f.id, f.name, f.price, f.quantity, c.name AS category_name "
                + "FROM foods f JOIN categories c ON f.category_id = c.id "
                + "WHERE f.is_active = 1 AND LOWER(f.name) LIKE ? ORDER BY f.id";
        return queryFoods(sql, "%" + keyword.trim().toLowerCase() + "%");
    }

    public FoodModel findById(int id) {
        String sql = "SELECT f.id, f.name, f.price, f.quantity, c.name AS category_name "
                + "FROM foods f JOIN categories c ON f.category_id = c.id "
                + "WHERE f.id = ? AND f.is_active = 1";
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapFood(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addFood(String name, double price, int quantity, int categoryId) {
        return executeUpdate(
                "INSERT INTO foods(name, price, quantity, category_id, is_active) VALUES (?, ?, ?, ?, 1)",
                name.trim(), price, quantity, categoryId
        );
    }

    public boolean updateFood(int id, String name, double price, int quantity, int categoryId) {
        return executeUpdate(
                "UPDATE foods SET name = ?, price = ?, quantity = ?, category_id = ? WHERE id = ? AND is_active = 1",
                name.trim(), price, quantity, categoryId, id
        );
    }

    public boolean deleteFood(int id) {
        return executeUpdate("UPDATE foods SET is_active = 0 WHERE id = ? AND is_active = 1", id);
    }

    public boolean categoryExists(int categoryId) {
        return exists("SELECT 1 FROM categories WHERE id = ?", categoryId);
    }

    private List<FoodModel> queryFoods(String sql, String param) {
        List<FoodModel> foods = new ArrayList<FoodModel>();
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                foods.add(mapFood(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return foods;
    }

    private FoodModel mapFood(ResultSet rs) throws SQLException {
        return new FoodModel(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getDouble("price"),
                rs.getInt("quantity"),
                rs.getString("category_name")
        );
    }

    private boolean exists(String sql, Object... params) {
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean executeUpdate(String sql, Object... params) {
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private void bindParams(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
