package presentation;

import model.AuthUser;
import service.OrderService;

class ChefScreen {
    private final ConsoleFormatter formatter;
    private final InputHelper input;
    private final OrderService orderService;

    ChefScreen(ConsoleFormatter formatter, InputHelper input, OrderService orderService) {
        this.formatter = formatter;
        this.input = input;
        this.orderService = orderService;
    }

    void show(AuthUser user) {
        while (true) {
            formatter.printSystemHeader("MENU ĐẦU BẾP - " + user.getFullName());
            formatter.printSection("Danh sách món cần xử lý");
            orderService.showChefOrders();
            formatter.printMenu("1. Cập nhật trạng thái món", "0. Đăng xuất");
            String choice = input.prompt("Chọn");

            if ("1".equals(choice)) {
                int itemId = input.promptPositiveInt("Nhập id món cần cập nhật");
                String currentStatus = orderService.getChefOrderStatus(itemId);
                if (currentStatus == null) {
                    formatter.printError("Không tìm thấy id món đang được gọi.");
                    continue;
                }
                if ("SERVED".equalsIgnoreCase(currentStatus) || "CANCELED".equalsIgnoreCase(currentStatus)) {
                    formatter.printError("Món này đã ở trạng thái cuối: " + currentStatus + ".");
                    continue;
                }
                String newStatus = input.promptChefStatus();
                if (orderService.updateChefOrderStatus(itemId, newStatus)) {
                    formatter.printSuccess("Cập nhật trạng thái thành công: " + currentStatus + " -> " + newStatus + ".");
                    if ("SERVED".equalsIgnoreCase(newStatus)) {
                        formatter.printInfo("Món đã SERVED sẽ không còn hiển thị trong danh sách đầu bếp.");
                    }
                } else {
                    formatter.printError("Cập nhật trạng thái thất bại.");
                }
            } else if ("0".equals(choice)) {
                return;
            } else {
                formatter.printError("Lựa chọn không hợp lệ.");
            }
        }
    }
}
