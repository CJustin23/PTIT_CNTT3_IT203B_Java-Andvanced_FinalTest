package presentation;

import model.AuthUser;
import service.AuthService;
import service.BillingService;
import service.FoodService;
import service.OrderService;
import service.TableService;
import service.UserService;

import java.util.Scanner;

public class RestaurantApplication {
    private final Scanner scanner = new Scanner(System.in);
    private final ConsoleFormatter formatter = new ConsoleFormatter();
    private final InputHelper input = new InputHelper(scanner, formatter);

    private final AuthService authService = new AuthService();
    private final FoodService foodService = new FoodService();
    private final TableService tableService = new TableService();
    private final UserService userService = new UserService();
    private final OrderService orderService = new OrderService();
    private final BillingService billingService = new BillingService();

    private final ManagerScreen managerScreen = new ManagerScreen(
            formatter, input, authService, foodService, tableService, userService, billingService
    );
    private final CustomerScreen customerScreen = new CustomerScreen(
            formatter, input, foodService, tableService, orderService, billingService
    );
    private final ChefScreen chefScreen = new ChefScreen(
            formatter, input, orderService
    );

    public void run() {
        while (true) {
            formatter.printSystemHeader("MENU CHINH");
            formatter.printMenu("1. Dang nhap", "2. Dang ky tai khoan khach hang", "0. Thoat");
            String choice = input.prompt("Chon");

            if ("1".equals(choice)) {
                handleLogin();
            } else if ("2".equals(choice)) {
                handleRegisterCustomer();
            } else if ("0".equals(choice)) {
                formatter.printSuccess("Tam biet.");
                return;
            } else {
                formatter.printError("Lua chon khong hop le.");
            }
        }
    }

    private void handleLogin() {
        while (true) {
            formatter.printSystemHeader("DANG NHAP");
            String username = input.promptNonBlank("Nhap tai khoan");
            String password = input.readPasswordMasked("Nhap mat khau");

            AuthUser user = authService.login(username, password);
            if (user == null) {
                formatter.printError("Tai khoan hoac mat khau sai, vui long nhap lai.");
                continue;
            }

            formatter.printSuccess("Dang nhap thanh cong. Xin chao " + user.getFullName() + ".");
            openRoleMenu(user);
            return;
        }
    }

    private void handleRegisterCustomer() {
        formatter.printSystemHeader("DANG KY KHACH HANG");
        String fullName = input.promptValidatedText("Ho va ten", 2, 100);
        String phone = input.promptPhoneNumber("So dien thoai");
        String username;
        while (true) {
            username = input.promptValidatedText("Ten dang nhap", 4, 50);
            if (authService.usernameExists(username)) {
                formatter.printError("Ten dang nhap da ton tai, vui long chon ten khac.");
            } else {
                break;
            }
        }

        if (authService.registerCustomer(fullName, phone, username, input.promptPasswordValid())) {
            formatter.printSuccess("Dang ky thanh cong. Tai khoan da duoc luu vao CSDL.");
        } else {
            formatter.printError("Dang ky that bai. Vui long kiem tra lai thong tin.");
        }
    }

    private void openRoleMenu(AuthUser user) {
        if ("MANAGER".equalsIgnoreCase(user.getRole())) {
            managerScreen.show(user.getFullName());
        } else if ("CHEF".equalsIgnoreCase(user.getRole())) {
            chefScreen.show(user);
        } else if ("CUSTOMER".equalsIgnoreCase(user.getRole())) {
            customerScreen.show(user);
        } else {
            formatter.printError("Khong xac dinh duoc quyen truy cap.");
        }
    }
}
