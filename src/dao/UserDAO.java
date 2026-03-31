package dao;

import model.AuthUser;
import model.UserModel;
import utils.DataConnect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public AuthUser login(String username, String password) {
        String sql = "SELECT username, fullname, role FROM users "
                + "WHERE username = ? AND password = ? AND status = 'ACTIVE'";
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new AuthUser(rs.getString("username"), rs.getString("fullname"), rs.getString("role"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean usernameExists(String username) {
        return exists("SELECT 1 FROM users WHERE username = ?", username.trim());
    }

    public boolean createUser(String username, String password, String fullName, String role) {
        return executeUpdate("INSERT INTO users(username, password, fullname, role, status) VALUES (?, ?, ?, ?, 'ACTIVE')",
                username.trim(), password, fullName.trim(), role);
    }

    public boolean createCustomer(String username, String password, String fullName, String phone) {
        return executeUpdate(
                "INSERT INTO users(username, password, fullname, phone, role, status) VALUES (?, ?, ?, ?, 'CUSTOMER', 'ACTIVE')",
                username.trim(), password, fullName.trim(), phone.trim()
        );
    }

    public List<UserModel> findAllUsers() {
        List<UserModel> users = new ArrayList<UserModel>();
        String sql = "SELECT id, username, fullname, role, status FROM users ORDER BY id";
        try (Connection conn = DataConnect.openConnect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                users.add(new UserModel(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("fullname"),
                        rs.getString("role"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public UserModel findByUsername(String username) {
        String sql = "SELECT id, username, fullname, role, status FROM users WHERE username = ?";
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new UserModel(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("fullname"),
                        rs.getString("role"),
                        rs.getString("status")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean disableUser(String username) {
        return executeUpdate("UPDATE users SET status = 'BANNED' WHERE username = ?", username.trim());
    }

    public int countActiveManagers() {
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) AS total FROM users WHERE role = 'MANAGER' AND status = 'ACTIVE'")) {
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt("total") : 0;
        } catch (SQLException e) {
            return 0;
        }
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
