package service;

import dao.OrderDAO;
import dao.TableDAO;
import model.OrderItemModel;

import java.util.LinkedHashMap;
import java.util.List;

public class OrderService extends BaseDisplayService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final TableDAO tableDAO = new TableDAO();

    public boolean placeOrder(String customerUsername, int tableId, LinkedHashMap<Integer, Integer> items) {
        return tableDAO.findById(tableId) != null
                && items != null
                && !items.isEmpty()
                && orderDAO.placeOrder(customerUsername, tableId, items);
    }

    public boolean hasCustomerOrders(String username) {
        return !orderDAO.findCustomerOrders(username).isEmpty();
    }

    public void showCustomerOrders(String username) {
        printOrders(orderDAO.findCustomerOrders(username), "THEO DOI MON DA GOI", false);
    }

    public void showCustomerOrdersGrouped(String username) {
        List<OrderItemModel> orders = orderDAO.findCustomerOrders(username);
        System.out.println();
        System.out.println("THEO DOI MON DA GOI");
        if (orders.isEmpty()) {
            System.out.println("Khong co du lieu.");
            return;
        }

        String currentTable = null;
        for (OrderItemModel order : orders) {
            if (!order.getTableNumber().equals(currentTable)) {
                if (currentTable != null) {
                    System.out.println("+------+------------------------+------+------------+--------------+----------------------+");
                }
                currentTable = order.getTableNumber();
                System.out.println();
                System.out.println("=== " + currentTable + " ===");
                System.out.println("+------+------------------------+------+------------+--------------+----------------------+");
                System.out.printf("| %-4s | %-22s | %-4s | %-10s | %-12s | %-20s |%n",
                        "ID", "Mon", "SL", "Gia", "Trang thai", "Thoi gian");
                System.out.println("+------+------------------------+------+------------+--------------+----------------------+");
            }
            System.out.printf("| %-4d | %-22s | %-4d | %-10.0f | %-12s | %-20s |%n",
                    order.getId(),
                    order.getFoodName(),
                    order.getQuantity(),
                    order.getUnitPrice(),
                    translateOrderStatus(order.getStatus()),
                    order.getCreatedAt());
        }
        System.out.println("+------+------------------------+------+------------+--------------+----------------------+");
    }

    public void showChefOrders() {
        printOrders(orderDAO.findChefOrders(), "DANH SACH MON CAN XU LY", true);
    }

    public String getCustomerOrderItemStatus(int itemId, String username) {
        return orderDAO.getCustomerOrderItemStatus(itemId, username);
    }

    public String getCustomerOrderItemStatus(int itemId, String username, int tableId) {
        return orderDAO.getCustomerOrderItemStatus(itemId, username, tableId);
    }

    public String getChefOrderStatus(int itemId) {
        return orderDAO.getChefOrderStatus(itemId);
    }

    public boolean cancelCustomerOrderItem(int itemId, String username) {
        return "PENDING".equalsIgnoreCase(orderDAO.getCustomerOrderItemStatus(itemId, username))
                && orderDAO.cancelCustomerOrderItem(itemId, username);
    }

    public boolean cancelCustomerOrderItem(int itemId, String username, int tableId) {
        return "PENDING".equalsIgnoreCase(orderDAO.getCustomerOrderItemStatus(itemId, username, tableId))
                && orderDAO.cancelCustomerOrderItem(itemId, username, tableId);
    }

    public boolean updateChefOrderStatus(int itemId, String newStatus) {
        String currentStatus = orderDAO.getChefOrderStatus(itemId);
        if (currentStatus == null
                || "SERVED".equalsIgnoreCase(currentStatus)
                || "CANCELED".equalsIgnoreCase(currentStatus)) {
            return false;
        }
        return "PENDING".equalsIgnoreCase(newStatus)
                || "COOKING".equalsIgnoreCase(newStatus)
                || "READY".equalsIgnoreCase(newStatus)
                || "SERVED".equalsIgnoreCase(newStatus)
                ? orderDAO.updateChefOrderStatus(itemId, newStatus.toUpperCase())
                : false;
    }
}
