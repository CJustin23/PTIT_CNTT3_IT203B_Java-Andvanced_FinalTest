package presentation;

import model.AuthUser;
import service.BillingService;
import service.FoodService;
import service.OrderService;
import service.TableService;

import java.util.LinkedHashMap;

class CustomerScreen {
    private final ConsoleFormatter formatter;
    private final InputHelper input;
    private final FoodService foodService;
    private final TableService tableService;
    private final OrderService orderService;
    private final BillingService billingService;

    CustomerScreen(ConsoleFormatter formatter, InputHelper input, FoodService foodService,
                   TableService tableService, OrderService orderService, BillingService billingService) {
        this.formatter = formatter;
        this.input = input;
        this.foodService = foodService;
        this.tableService = tableService;
        this.orderService = orderService;
        this.billingService = billingService;
    }

    void show(AuthUser user) {
        try {
            while (true) {
                formatter.printSystemHeader("MENU KHACH HANG - " + user.getFullName());
                formatter.printMenu(
                        "1. Xem thuc don",
                        "2. Dat mon theo nhieu ban",
                        "3. Theo doi mon da goi",
                        "4. Huy goi do",
                        "5. Xem hoa don / tong tien",
                        "0. Dang xuat"
                );
                String choice = input.prompt("Chon");

                if ("1".equals(choice)) {
                    showFoodMenu(user);
                } else if ("2".equals(choice)) {
                    handlePlaceOrder(user);
                } else if ("3".equals(choice)) {
                    showMyOrders(user);
                } else if ("4".equals(choice)) {
                    handleCancelOrder(user);
                } else if ("5".equals(choice)) {
                    showMyBills(user);
                } else if ("0".equals(choice)) {
                    return;
                } else {
                    formatter.printError("Lua chon khong hop le.");
                }
            }
        } catch (CustomerLogoutException ignored) {
            return;
        }
    }

    private void showFoodMenu(AuthUser user) {
        while (true) {
            formatter.printSystemHeader("THUC DON");
            foodService.showCustomerMenu();
            formatter.printMenu("1. Dat mon", "0. Quay lai");
            String choice = input.prompt("Chon");

            if ("1".equals(choice)) {
                handlePlaceOrder(user);
            } else if ("0".equals(choice)) {
                return;
            } else {
                formatter.printError("Lua chon khong hop le.");
            }
        }
    }

    private void showMyOrders(AuthUser user) {
        formatter.printSystemHeader("THEO DOI MON DA GOI");
        if (!orderService.hasCustomerOrders(user.getUsername())) {
            formatter.printError("Ban chua co mon nao da dat.");
            input.waitForEnter();
            return;
        }
        orderService.showCustomerOrdersGrouped(user.getUsername());
        input.waitForEnter();
    }

    private void showMyBills(AuthUser user) {
        formatter.printSystemHeader("HOA DON CUA BAN");
        if (!billingService.hasCustomerBills(user.getUsername())) {
            formatter.printError("Ban chua co hoa don nao can thanh toan.");
            input.waitForEnter();
            return;
        }
        billingService.showCustomerBills(user.getUsername());
        input.waitForEnter();
    }

    private void handlePlaceOrder(AuthUser user) {
        if (!tableService.hasEmptyTables()) {
            formatter.printError("Khong con ban trong. He thong se dang xuat.");
            input.waitForEnter();
            throw new CustomerLogoutException();
        }
        formatter.printSystemHeader("DAT MON THEO NHIEU BAN");
        int emptyTableCount = tableService.countEmptyTables();
        int tableCount;
        while (true) {
            tableCount = input.promptPositiveInt("Ban muon dat bao nhieu ban");
            if (tableCount <= emptyTableCount) {
                break;
            }
            formatter.printError("Chi con " + emptyTableCount + " ban trong, khong the dat " + tableCount + " ban.");
        }
        for (int i = 1; i <= tableCount; i++) {
            formatter.printSection("Ban thu " + i);
            if (!placeOrderForSingleTable(user)) {
                formatter.printError("Dat mon that bai o ban thu " + i + ".");
            }
        }
        input.waitForEnter();
    }

    private boolean placeOrderForSingleTable(AuthUser user) {
        formatter.printSection("Danh sach ban");
        tableService.showEmptyTables();
        int tableId = input.promptPositiveInt("Nhap id ban muon chon");
        if (!tableService.tableExists(tableId)) {
            formatter.printError("Id ban khong ton tai.");
            return false;
        }
        if (!tableService.isEmptyTable(tableId)) {
            formatter.printError("Ban nay khong con trong.");
            return false;
        }

        formatter.printSection("Danh sach mon");
        foodService.showCustomerMenu();
        LinkedHashMap<Integer, Integer> items = new LinkedHashMap<Integer, Integer>();
        while (true) {
            int foodId = input.promptPositiveInt("Nhap id mon muon goi");
            String foodSummary = foodService.getFoodSummary(foodId);
            if (foodSummary == null) {
                formatter.printError("Id mon khong ton tai.");
                continue;
            }
            formatter.printInfo(foodSummary);
            items.put(foodId, input.promptPositiveInt("Nhap so luong"));
            if (!input.confirm("Ban co muon them mon khac cho ban nay")) {
                break;
            }
        }

        if (orderService.placeOrder(user.getUsername(), tableId, items)) {
            formatter.printSuccess("Dat mon thanh cong cho ban " + tableId + ".");
            return true;
        }
        formatter.printError("Dat mon that bai. Kiem tra lai ton kho, ban an hoac du lieu nhap.");
        return false;
    }

    private void handleCancelOrder(AuthUser user) {
        formatter.printSystemHeader("HUY MON");
        if (!orderService.hasCustomerOrders(user.getUsername())) {
            formatter.printError("Ban chua co mon nao da dat.");
            input.waitForEnter();
            return;
        }

        orderService.showCustomerOrdersGrouped(user.getUsername());
        int itemId = input.promptPositiveInt("Nhap id mon da dat muon huy");
        String status = orderService.getCustomerOrderItemStatus(itemId, user.getUsername());
        if (status == null) {
            formatter.printError("Khong tim thay mon da dat cua ban.");
            input.waitForEnter();
            return;
        }
        if (!"PENDING".equalsIgnoreCase(status)) {
            formatter.printError("Khong the huy mon vi trang thai hien tai la " + status + ".");
            input.waitForEnter();
            return;
        }
        if (orderService.cancelCustomerOrderItem(itemId, user.getUsername())) {
            formatter.printSuccess("Huy mon thanh cong.");
        } else {
            formatter.printError("Huy mon that bai.");
        }
        input.waitForEnter();
    }

    private static class CustomerLogoutException extends RuntimeException {
    }
}
