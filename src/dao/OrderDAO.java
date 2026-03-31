package dao;

import model.BillInfo;
import model.OrderItemModel;
import utils.DataConnect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderDAO {
    public boolean placeOrder(String customerUsername, int tableId, LinkedHashMap<Integer, Integer> items) {
        Connection conn = null;
        try {
            conn = DataConnect.openConnect();
            conn.setAutoCommit(false);

            int orderId;
            try (PreparedStatement createOrder = conn.prepareStatement(
                    "INSERT INTO orders(customer_username, table_id, amount) VALUES (?, ?, 0)",
                    Statement.RETURN_GENERATED_KEYS)) {
                createOrder.setString(1, customerUsername);
                createOrder.setInt(2, tableId);
                if (createOrder.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                ResultSet keys = createOrder.getGeneratedKeys();
                if (!keys.next()) {
                    conn.rollback();
                    return false;
                }
                orderId = keys.getInt(1);
            }

            for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
                int foodId = entry.getKey();
                int orderQty = entry.getValue();
                double price;
                int stock;

                try (PreparedStatement getFood = conn.prepareStatement(
                        "SELECT price, quantity FROM foods WHERE id = ? FOR UPDATE")) {
                    getFood.setInt(1, foodId);
                    ResultSet rs = getFood.executeQuery();
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    price = rs.getDouble("price");
                    stock = rs.getInt("quantity");
                }

                if (stock < orderQty) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement insertItem = conn.prepareStatement(
                        "INSERT INTO order_items(order_id, food_id, quantity, unit_price, status) VALUES (?, ?, ?, ?, 'PENDING')");
                     PreparedStatement updateStock = conn.prepareStatement(
                             "UPDATE foods SET quantity = quantity - ? WHERE id = ?");
                     PreparedStatement updateTableStatus = conn.prepareStatement(
                             "UPDATE restaurant_tables SET status = 'OCCUPIED' WHERE id = ?")) {
                    insertItem.setInt(1, orderId);
                    insertItem.setInt(2, foodId);
                    insertItem.setInt(3, orderQty);
                    insertItem.setDouble(4, price);
                    insertItem.executeUpdate();

                    updateStock.setInt(1, orderQty);
                    updateStock.setInt(2, foodId);
                    updateStock.executeUpdate();

                    updateTableStatus.setInt(1, tableId);
                    updateTableStatus.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            return false;
        } finally {
            resetAutoCommit(conn);
        }
    }

    public List<OrderItemModel> findCustomerOrders(String username) {
        String sql = "SELECT oi.id, o.customer_username, rt.table_number, f.name, oi.quantity, oi.unit_price, oi.status, o.created_at "
                + "FROM order_items oi "
                + "JOIN orders o ON oi.order_id = o.id "
                + "JOIN foods f ON oi.food_id = f.id "
                + "JOIN restaurant_tables rt ON o.table_id = rt.id "
                + "WHERE o.customer_username = ? ORDER BY rt.table_number, oi.id DESC";
        return queryOrders(sql, username);
    }

    public List<OrderItemModel> findCustomerOrdersByTable(String username, int tableId) {
        String sql = "SELECT oi.id, o.customer_username, rt.table_number, f.name, oi.quantity, oi.unit_price, oi.status, o.created_at "
                + "FROM order_items oi "
                + "JOIN orders o ON oi.order_id = o.id "
                + "JOIN foods f ON oi.food_id = f.id "
                + "JOIN restaurant_tables rt ON o.table_id = rt.id "
                + "WHERE o.customer_username = ? AND o.table_id = ? ORDER BY oi.id DESC";
        return queryOrders(sql, username, Integer.valueOf(tableId));
    }

    public boolean customerHasOrdersOnTable(String username, int tableId) {
        String sql = "SELECT 1 FROM orders WHERE customer_username = ? AND table_id = ? LIMIT 1";
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, tableId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }

    public List<OrderItemModel> findChefOrders() {
        String sql = "SELECT oi.id, o.customer_username, rt.table_number, f.name, oi.quantity, oi.unit_price, oi.status, o.created_at "
                + "FROM order_items oi "
                + "JOIN orders o ON oi.order_id = o.id "
                + "JOIN foods f ON oi.food_id = f.id "
                + "JOIN restaurant_tables rt ON o.table_id = rt.id "
                + "WHERE oi.status NOT IN ('CANCELED', 'SERVED') "
                + "ORDER BY FIELD(oi.status, 'PENDING', 'COOKING', 'READY', 'SERVED'), oi.id";
        return queryOrders(sql);
    }

    public String getCustomerOrderItemStatus(int itemId, String username) {
        String sql = "SELECT oi.status FROM order_items oi "
                + "JOIN orders o ON oi.order_id = o.id "
                + "WHERE oi.id = ? AND o.customer_username = ?";
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setString(2, username);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString("status") : null;
        } catch (SQLException e) {
            return null;
        }
    }

    public String getCustomerOrderItemStatus(int itemId, String username, int tableId) {
        String sql = "SELECT oi.status FROM order_items oi "
                + "JOIN orders o ON oi.order_id = o.id "
                + "WHERE oi.id = ? AND o.customer_username = ? AND o.table_id = ?";
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setString(2, username);
            ps.setInt(3, tableId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString("status") : null;
        } catch (SQLException e) {
            return null;
        }
    }

    public String getChefOrderStatus(int itemId) {
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement("SELECT status FROM order_items WHERE id = ?")) {
            ps.setInt(1, itemId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString("status") : null;
        } catch (SQLException e) {
            return null;
        }
    }

    public boolean cancelCustomerOrderItem(int itemId, String username) {
        Connection conn = null;
        try {
            conn = DataConnect.openConnect();
            conn.setAutoCommit(false);

            int foodId;
            int quantity;
            try (PreparedStatement getItem = conn.prepareStatement(
                    "SELECT oi.food_id, oi.quantity FROM order_items oi "
                            + "JOIN orders o ON oi.order_id = o.id "
                            + "WHERE oi.id = ? AND o.customer_username = ? AND oi.status = 'PENDING' FOR UPDATE")) {
                getItem.setInt(1, itemId);
                getItem.setString(2, username);
                ResultSet rs = getItem.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    return false;
                }
                foodId = rs.getInt("food_id");
                quantity = rs.getInt("quantity");
            }

            try (PreparedStatement updateItem = conn.prepareStatement("UPDATE order_items SET status = 'CANCELED' WHERE id = ?");
                 PreparedStatement restoreStock = conn.prepareStatement("UPDATE foods SET quantity = quantity + ? WHERE id = ?")) {
                updateItem.setInt(1, itemId);
                updateItem.executeUpdate();
                restoreStock.setInt(1, quantity);
                restoreStock.setInt(2, foodId);
                restoreStock.executeUpdate();
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            return false;
        } finally {
            resetAutoCommit(conn);
        }
    }

    public boolean cancelCustomerOrderItem(int itemId, String username, int tableId) {
        Connection conn = null;
        try {
            conn = DataConnect.openConnect();
            conn.setAutoCommit(false);

            int foodId;
            int quantity;
            try (PreparedStatement getItem = conn.prepareStatement(
                    "SELECT oi.food_id, oi.quantity FROM order_items oi "
                            + "JOIN orders o ON oi.order_id = o.id "
                            + "WHERE oi.id = ? AND o.customer_username = ? AND o.table_id = ? AND oi.status = 'PENDING' FOR UPDATE")) {
                getItem.setInt(1, itemId);
                getItem.setString(2, username);
                getItem.setInt(3, tableId);
                ResultSet rs = getItem.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    return false;
                }
                foodId = rs.getInt("food_id");
                quantity = rs.getInt("quantity");
            }

            try (PreparedStatement updateItem = conn.prepareStatement("UPDATE order_items SET status = 'CANCELED' WHERE id = ?");
                 PreparedStatement restoreStock = conn.prepareStatement("UPDATE foods SET quantity = quantity + ? WHERE id = ?")) {
                updateItem.setInt(1, itemId);
                updateItem.executeUpdate();
                restoreStock.setInt(1, quantity);
                restoreStock.setInt(2, foodId);
                restoreStock.executeUpdate();
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            return false;
        } finally {
            resetAutoCommit(conn);
        }
    }

    public boolean updateChefOrderStatus(int itemId, String status) {
        return executeUpdate("UPDATE order_items SET status = ? WHERE id = ?", status, itemId);
    }

    public List<BillInfo> findPendingBills() {
        List<BillInfo> bills = new ArrayList<BillInfo>();
        String sql = "SELECT rt.id, rt.table_number, COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS amount "
                + "FROM restaurant_tables rt "
                + "JOIN orders o ON rt.id = o.table_id AND o.checked_out_at IS NULL "
                + "JOIN order_items oi ON o.id = oi.order_id AND oi.status <> 'CANCELED' "
                + "GROUP BY rt.id, rt.table_number ORDER BY rt.id";
        try (Connection conn = DataConnect.openConnect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                bills.add(new BillInfo(rs.getInt("id"), rs.getString("table_number"), rs.getDouble("amount")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bills;
    }

    public List<BillInfo> findPendingBillsByCustomer(String username) {
        List<BillInfo> bills = new ArrayList<BillInfo>();
        String sql = "SELECT rt.id, rt.table_number, COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS amount "
                + "FROM restaurant_tables rt "
                + "JOIN orders o ON rt.id = o.table_id AND o.checked_out_at IS NULL "
                + "JOIN order_items oi ON o.id = oi.order_id AND oi.status <> 'CANCELED' "
                + "WHERE o.customer_username = ? "
                + "GROUP BY rt.id, rt.table_number ORDER BY rt.id";
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                bills.add(new BillInfo(rs.getInt("id"), rs.getString("table_number"), rs.getDouble("amount")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bills;
    }

    public BillInfo calculateBillByTable(int tableId) {
        String sql = "SELECT rt.id, rt.table_number, COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS amount "
                + "FROM restaurant_tables rt "
                + "LEFT JOIN orders o ON rt.id = o.table_id AND o.checked_out_at IS NULL "
                + "LEFT JOIN order_items oi ON o.id = oi.order_id AND oi.status <> 'CANCELED' "
                + "WHERE rt.id = ? GROUP BY rt.id, rt.table_number";
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new BillInfo(rs.getInt("id"), rs.getString("table_number"), rs.getDouble("amount"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean checkoutTable(int tableId, double amount) {
        Connection conn = null;
        try {
            conn = DataConnect.openConnect();
            conn.setAutoCommit(false);
            Timestamp checkedOutAt = new Timestamp(System.currentTimeMillis());

            try (PreparedStatement updateOrders = conn.prepareStatement(
                    "UPDATE orders SET amount = ?, checked_out_at = ? WHERE table_id = ? AND checked_out_at IS NULL");
                 PreparedStatement updateTable = conn.prepareStatement(
                         "UPDATE restaurant_tables SET status = 'EMPTY' WHERE id = ?")) {
                updateOrders.setDouble(1, amount);
                updateOrders.setTimestamp(2, checkedOutAt);
                updateOrders.setInt(3, tableId);
                if (updateOrders.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                updateTable.setInt(1, tableId);
                updateTable.executeUpdate();
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            return false;
        } finally {
            resetAutoCommit(conn);
        }
    }

    private List<OrderItemModel> queryOrders(String sql, Object... params) {
        List<OrderItemModel> orders = new ArrayList<OrderItemModel>();
        try (Connection conn = DataConnect.openConnect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                orders.add(new OrderItemModel(
                        rs.getInt("id"),
                        rs.getString("customer_username"),
                        rs.getString("table_number"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getString("status"),
                        String.valueOf(rs.getTimestamp("created_at"))
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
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

    private void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException ignored) {
        }
    }

    private void resetAutoCommit(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
    }
}
