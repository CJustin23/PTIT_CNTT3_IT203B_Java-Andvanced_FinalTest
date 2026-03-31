package presentation;

import model.BillInfo;
import service.AuthService;
import service.BillingService;
import service.FoodService;
import service.TableService;
import service.UserService;

class ManagerScreen {
    private final ConsoleFormatter formatter;
    private final InputHelper input;
    private final AuthService authService;
    private final FoodService foodService;
    private final TableService tableService;
    private final UserService userService;
    private final BillingService billingService;

    ManagerScreen(ConsoleFormatter formatter, InputHelper input, AuthService authService,
                  FoodService foodService, TableService tableService, UserService userService,
                  BillingService billingService) {
        this.formatter = formatter;
        this.input = input;
        this.authService = authService;
        this.foodService = foodService;
        this.tableService = tableService;
        this.userService = userService;
        this.billingService = billingService;
    }

    void show(String managerName) {
        while (true) {
            formatter.printSystemHeader("MENU QUẢN LÝ - " + managerName);
            formatter.printMenu("1. Quản lý thực đơn", "2. Quản lý bàn ăn", "3. Thanh toán và hóa đơn",
                    "4. Quản lý người dùng", "0. Đăng xuất");
            String choice = input.prompt("Chọn");
            if ("1".equals(choice)) {
                showFoodMenu();
            } else if ("2".equals(choice)) {
                showTableMenu();
            } else if ("3".equals(choice)) {
                showBillingMenu();
            } else if ("4".equals(choice)) {
                showUserMenu();
            } else if ("0".equals(choice)) {
                return;
            } else {
                formatter.printError("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void showFoodMenu() {
        while (true) {
            formatter.printSystemHeader("QUẢN LÝ THỰC ĐƠN");
            formatter.printSection("Danh sách món");
            foodService.showAllFoods();
            formatter.printMenu("1. Thêm món", "2. Sửa món", "3. Xóa món", "4. Tìm kiếm món theo tên", "0. Quay lại");
            String choice = input.prompt("Chọn");

            if ("1".equals(choice)) {
                String name = input.promptValidatedText("Tên món", 2, 100);
                double price = input.promptPositiveDouble("Giá tiền");
                int quantity = input.promptNonNegativeInt("Số lượng");
                int categoryId = input.promptCategoryId();
                if (foodService.addFood(name, price, quantity, categoryId)) {
                    formatter.printSuccess("Thêm món thành công.");
                } else {
                    formatter.printError("Thêm món thất bại. Dữ liệu không hợp lệ hoặc bị trùng.");
                }
            } else if ("2".equals(choice)) {
                int id = input.promptPositiveInt("Nhập id món cần sửa");
                String current = foodService.getFoodSummary(id);
                if (current == null) {
                    formatter.printError("Không tìm thấy id món.");
                    continue;
                }
                formatter.printInfo("Thông tin hiện tại: " + current);
                String name = input.promptValidatedText("Tên món mới", 2, 100);
                double price = input.promptPositiveDouble("Giá mới");
                int quantity = input.promptNonNegativeInt("Số lượng mới");
                int categoryId = input.promptCategoryId();
                if (foodService.updateFood(id, name, price, quantity, categoryId)) {
                    formatter.printSuccess("Cập nhật món thành công.");
                } else {
                    formatter.printError("Cập nhật món thất bại.");
                }
            } else if ("3".equals(choice)) {
                int id = input.promptPositiveInt("Nhập id món cần xóa");
                String current = foodService.getFoodSummary(id);
                if (current == null) {
                    formatter.printError("Không tìm thấy id món.");
                    continue;
                }
                formatter.printInfo("Thông tin món: " + current);
                if (input.confirm("Bạn có chắc chắn muốn xóa món này")) {
                    if (foodService.deleteFood(id)) {
                        formatter.printSuccess("Xóa món thành công.");
                    } else {
                        formatter.printError("Xóa món thất bại.");
                    }
                }
            } else if ("4".equals(choice)) {
                foodService.searchFood(input.promptNonBlank("Nhập tên món cần tìm"));
            } else if ("0".equals(choice)) {
                return;
            } else {
                formatter.printError("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void showTableMenu() {
        while (true) {
            formatter.printSystemHeader("QUẢN LÝ BÀN ĂN");
            formatter.printSection("Danh sách bàn");
            tableService.showTables();
            formatter.printMenu("1. Thêm bàn", "2. Sửa bàn", "3. Xóa bàn", "4. Tìm kiếm bàn", "0. Quay lại");
            String choice = input.prompt("Chọn");

            if ("1".equals(choice)) {
                if (tableService.addTable(input.promptValidatedText("Số bàn", 2, 30), input.promptTableStatus())) {
                    formatter.printSuccess("Thêm bàn thành công.");
                } else {
                    formatter.printError("Thêm bàn thất bại. Kiểm tra dữ liệu hoặc trùng số bàn.");
                }
            } else if ("2".equals(choice)) {
                int id = input.promptPositiveInt("Nhập id bàn cần sửa");
                String current = tableService.getTableSummary(id);
                if (current == null) {
                    formatter.printError("Không tìm thấy id bàn.");
                    continue;
                }
                formatter.printInfo("Thông tin hiện tại: " + current);
                if (tableService.updateTable(id, input.promptValidatedText("Số bàn mới", 2, 30), input.promptTableStatus())) {
                    formatter.printSuccess("Cập nhật bàn thành công.");
                } else {
                    formatter.printError("Cập nhật bàn thất bại.");
                }
            } else if ("3".equals(choice)) {
                int id = input.promptPositiveInt("Nhập id bàn cần xóa");
                String current = tableService.getTableSummary(id);
                if (current == null) {
                    formatter.printError("Không tìm thấy id bàn.");
                    continue;
                }
                formatter.printInfo("Thông tin bàn: " + current);
                if (input.confirm("Bạn có chắc chắn muốn xóa bàn này")) {
                    if (tableService.deleteTable(id)) {
                        formatter.printSuccess("Xóa bàn thành công.");
                    } else {
                        formatter.printError("Xóa bàn thất bại.");
                    }
                }
            } else if ("4".equals(choice)) {
                tableService.searchTable(input.promptNonBlank("Nhập số bàn cần tìm"));
            } else if ("0".equals(choice)) {
                return;
            } else {
                formatter.printError("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void showBillingMenu() {
        while (true) {
            formatter.printSystemHeader("THANH TOÁN VÀ HÓA ĐƠN");
            formatter.printSection("Danh sách bàn chưa checkout");
            billingService.showPendingBills();
            formatter.printMenu("1. Tính tổng tiền theo bàn", "2. Checkout theo bàn", "0. Quay lại");
            String choice = input.prompt("Chọn");

            if ("1".equals(choice)) {
                BillInfo billInfo = billingService.calculateBillByTable(input.promptPositiveInt("Nhập id bàn cần tính tiền"));
                if (billInfo == null) {
                    formatter.printError("Không tìm thấy bàn.");
                } else {
                    formatter.printSuccess("Hóa đơn bàn " + billInfo.getTableNumber() + ": " + (long) billInfo.getAmount());
                }
            } else if ("2".equals(choice)) {
                int tableId = input.promptPositiveInt("Nhập id bàn cần checkout");
                BillInfo billInfo = billingService.calculateBillByTable(tableId);
                if (billInfo == null) {
                    formatter.printError("Không tìm thấy bàn.");
                    continue;
                }
                formatter.printInfo("Tổng tiền thanh toán: " + (long) billInfo.getAmount());
                if (billInfo.getAmount() <= 0) {
                    formatter.printError("Bàn này không có món nào cần thanh toán.");
                    continue;
                }
                if (input.confirm("Xác nhận checkout bàn này")) {
                    if (billingService.checkoutTable(tableId)) {
                        formatter.printSuccess("Checkout thành công. Đã lưu checked_out_at và cập nhật trạng thái bàn.");
                    } else {
                        formatter.printError("Checkout thất bại.");
                    }
                }
            } else if ("0".equals(choice)) {
                return;
            } else {
                formatter.printError("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void showUserMenu() {
        while (true) {
            formatter.printSystemHeader("QUẢN LÝ NGƯỜI DÙNG");
            formatter.printSection("Danh sách tài khoản");
            userService.showAllUsers();
            formatter.printMenu("1. Tạo tài khoản đầu bếp mới", "2. Vô hiệu hóa tài khoản", "0. Quay lại");
            String choice = input.prompt("Chọn");

            if ("1".equals(choice)) {
                String fullName = input.promptValidatedText("Họ và tên đầu bếp", 2, 100);
                String username;
                while (true) {
                    username = input.promptValidatedText("Tên đăng nhập đầu bếp", 4, 50);
                    if (authService.usernameExists(username)) {
                        formatter.printError("Tên đăng nhập đã tồn tại.");
                    } else {
                        break;
                    }
                }
                if (userService.createChefAccount(fullName, username, input.promptPasswordValid())) {
                    formatter.printSuccess("Tạo tài khoản đầu bếp thành công.");
                } else {
                    formatter.printError("Tạo tài khoản đầu bếp thất bại.");
                }
            } else if ("2".equals(choice)) {
                String username = input.promptValidatedText("Nhập username cần vô hiệu hóa", 4, 50);
                String userSummary = userService.getUserSummary(username);
                if (userSummary == null) {
                    formatter.printError("Không tìm thấy tài khoản.");
                    continue;
                }
                formatter.printInfo("Thông tin tài khoản: " + userSummary);
                if (input.confirm("Xác nhận vô hiệu hóa tài khoản này")) {
                    if (userService.disableUser(username)) {
                        formatter.printSuccess("Vô hiệu hóa tài khoản thành công.");
                    } else {
                        formatter.printError("Vô hiệu hóa thất bại. Có thể đây là quản lý active duy nhất.");
                    }
                }
            } else if ("0".equals(choice)) {
                return;
            } else {
                formatter.printError("Lựa chọn không hợp lệ.");
            }
        }
    }
}
