package service;

import model.BillInfo;
import model.FoodModel;
import model.OrderItemModel;
import model.TableModel;
import model.UserModel;

import java.util.List;

public abstract class BaseDisplayService {
    protected void printFoods(List<FoodModel> foods, String title) {
        System.out.println();
        System.out.println(title);
        System.out.println("+------+------------------------+------------+------------+--------------+");
        System.out.printf("| %-4s | %-22s | %-10s | %-10s | %-12s |%n", "ID", "Tên món", "Giá", "Số lượng", "Loại");
        System.out.println("+------+------------------------+------------+------------+--------------+");
        if (foods.isEmpty()) {
            System.out.printf("| %-4s | %-22s | %-10s | %-10s | %-12s |%n", "", "Không có dữ liệu", "", "", "");
        } else {
            for (FoodModel food : foods) {
                System.out.printf("| %-4d | %-22s | %-10.0f | %-10d | %-12s |%n",
                        food.getId(), food.getName(), food.getPrice(), food.getQuantity(), translateCategory(food.getCategoryName()));
            }
        }
        System.out.println("+------+------------------------+------------+------------+--------------+");
    }

    protected void printTables(List<TableModel> tables, String title) {
        System.out.println();
        System.out.println(title);
        System.out.println("+------+------------------------+--------------+");
        System.out.printf("| %-4s | %-22s | %-12s |%n", "ID", "Số bàn", "Trạng thái");
        System.out.println("+------+------------------------+--------------+");
        if (tables.isEmpty()) {
            System.out.printf("| %-4s | %-22s | %-12s |%n", "", "Không có dữ liệu", "");
        } else {
            for (TableModel table : tables) {
                System.out.printf("| %-4d | %-22s | %-12s |%n",
                        table.getId(), table.getTableNumber(), translateTableStatus(table.getStatus()));
            }
        }
        System.out.println("+------+------------------------+--------------+");
    }

    protected void printUsers(List<UserModel> users, String title) {
        System.out.println();
        System.out.println(title);
        System.out.println("+------+----------------+------------------------+--------------+--------------+");
        System.out.printf("| %-4s | %-14s | %-22s | %-12s | %-12s |%n", "ID", "Tài khoản", "Họ tên", "Vai trò", "Trạng thái");
        System.out.println("+------+----------------+------------------------+--------------+--------------+");
        if (users.isEmpty()) {
            System.out.printf("| %-4s | %-14s | %-22s | %-12s | %-12s |%n", "", "Không có dữ liệu", "", "", "");
        } else {
            for (UserModel user : users) {
                System.out.printf("| %-4d | %-14s | %-22s | %-12s | %-12s |%n",
                        user.getId(), user.getUsername(), user.getFullName(),
                        translateRole(user.getRole()), translateUserStatus(user.getStatus()));
            }
        }
        System.out.println("+------+----------------+------------------------+--------------+--------------+");
    }

    protected void printOrders(List<OrderItemModel> orders, String title, boolean includeCustomer) {
        System.out.println();
        System.out.println(title);
        if (includeCustomer) {
            System.out.println("+------+----------------+------------+------------------------+------+--------------+");
            System.out.printf("| %-4s | %-14s | %-10s | %-22s | %-4s | %-12s |%n", "ID", "Khách hàng", "Bàn", "Món", "SL", "Trạng thái");
            System.out.println("+------+----------------+------------+------------------------+------+--------------+");
            if (orders.isEmpty()) {
                System.out.printf("| %-4s | %-14s | %-10s | %-22s | %-4s | %-12s |%n", "", "Không có dữ liệu", "", "", "", "");
            } else {
                for (OrderItemModel order : orders) {
                    System.out.printf("| %-4d | %-14s | %-10s | %-22s | %-4d | %-12s |%n",
                            order.getId(), order.getCustomerUsername(), order.getTableNumber(),
                            order.getFoodName(), order.getQuantity(), translateOrderStatus(order.getStatus()));
                }
            }
            System.out.println("+------+----------------+------------+------------------------+------+--------------+");
        } else {
            System.out.println("+------+------------+------------------------+------+------------+--------------+----------------------+");
            System.out.printf("| %-4s | %-10s | %-22s | %-4s | %-10s | %-12s | %-20s |%n", "ID", "Bàn", "Món", "SL", "Giá", "Trạng thái", "Thời gian");
            System.out.println("+------+------------+------------------------+------+------------+--------------+----------------------+");
            if (orders.isEmpty()) {
                System.out.printf("| %-4s | %-10s | %-22s | %-4s | %-10s | %-12s | %-20s |%n", "", "Không có dữ liệu", "", "", "", "", "");
            } else {
                for (OrderItemModel order : orders) {
                    System.out.printf("| %-4d | %-10s | %-22s | %-4d | %-10.0f | %-12s | %-20s |%n",
                            order.getId(), order.getTableNumber(), order.getFoodName(), order.getQuantity(),
                            order.getUnitPrice(), translateOrderStatus(order.getStatus()), order.getCreatedAt());
                }
            }
            System.out.println("+------+------------+------------------------+------+------------+--------------+----------------------+");
        }
    }

    protected void printBills(List<BillInfo> bills, String title) {
        System.out.println();
        System.out.println(title);
        System.out.println("+------+------------------------+--------------+");
        System.out.printf("| %-4s | %-22s | %-12s |%n", "ID", "Số bàn", "Tổng tiền");
        System.out.println("+------+------------------------+--------------+");
        if (bills.isEmpty()) {
            System.out.printf("| %-4s | %-22s | %-12s |%n", "", "Không có dữ liệu", "");
        } else {
            for (BillInfo bill : bills) {
                System.out.printf("| %-4d | %-22s | %-12.0f |%n", bill.getTableId(), bill.getTableNumber(), bill.getAmount());
            }
        }
        System.out.println("+------+------------------------+--------------+");
    }

    protected String toFoodSummary(FoodModel food) {
        if (food == null) {
            return null;
        }
        return String.format("ID=%d | Tên=%s | Giá=%.0f | Số lượng=%d | Loại=%s",
                food.getId(), food.getName(), food.getPrice(), food.getQuantity(), translateCategory(food.getCategoryName()));
    }

    protected String toTableSummary(TableModel table) {
        if (table == null) {
            return null;
        }
        return String.format("ID=%d | Bàn=%s | Trạng thái=%s",
                table.getId(), table.getTableNumber(), translateTableStatus(table.getStatus()));
    }

    protected String toUserSummary(UserModel user) {
        if (user == null) {
            return null;
        }
        return String.format("ID=%d | Username=%s | Họ tên=%s | Vai trò=%s | Trạng thái=%s",
                user.getId(), user.getUsername(), user.getFullName(), translateRole(user.getRole()), translateUserStatus(user.getStatus()));
    }

    protected String translateCategory(String category) {
        if ("FOOD".equalsIgnoreCase(category)) {
            return "Đồ ăn";
        }
        if ("DRINK".equalsIgnoreCase(category)) {
            return "Đồ uống";
        }
        return category;
    }

    protected String translateTableStatus(String status) {
        if ("EMPTY".equalsIgnoreCase(status)) {
            return "Trống";
        }
        if ("OCCUPIED".equalsIgnoreCase(status)) {
            return "Đang phục vụ";
        }
        if ("RESERVED".equalsIgnoreCase(status)) {
            return "Đã đặt";
        }
        return status;
    }

    protected String translateUserStatus(String status) {
        if ("ACTIVE".equalsIgnoreCase(status)) {
            return "Hoạt động";
        }
        if ("BANNED".equalsIgnoreCase(status)) {
            return "Bị khóa";
        }
        return status;
    }

    protected String translateRole(String role) {
        if ("MANAGER".equalsIgnoreCase(role)) {
            return "Quản lý";
        }
        if ("CHEF".equalsIgnoreCase(role)) {
            return "Đầu bếp";
        }
        if ("CUSTOMER".equalsIgnoreCase(role)) {
            return "Khách hàng";
        }
        return role;
    }

    protected String translateOrderStatus(String status) {
        if ("PENDING".equalsIgnoreCase(status)) {
            return "Chờ xử lý";
        }
        if ("COOKING".equalsIgnoreCase(status)) {
            return "Đang nấu";
        }
        if ("READY".equalsIgnoreCase(status)) {
            return "Sẵn sàng";
        }
        if ("SERVED".equalsIgnoreCase(status)) {
            return "Đã phục vụ";
        }
        if ("CANCELED".equalsIgnoreCase(status)) {
            return "Đã hủy";
        }
        return status;
    }
}
