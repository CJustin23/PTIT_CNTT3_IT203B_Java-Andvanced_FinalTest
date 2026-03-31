package presentation;

import java.io.Console;
import java.util.Scanner;

class InputHelper {
    private final Scanner scanner;
    private final ConsoleFormatter formatter;

    InputHelper(Scanner scanner, ConsoleFormatter formatter) {
        this.scanner = scanner;
        this.formatter = formatter;
    }

    String prompt(String label) {
        System.out.print(formatter.promptPrefix() + label + formatter.promptSuffix());
        return scanner.nextLine().trim();
    }

    String promptNonBlank(String label) {
        while (true) {
            String value = prompt(label);
            if (!value.isEmpty()) {
                return value;
            }
            formatter.printError("Thong tin khong duoc de trong.");
        }
    }

    String promptValidatedText(String label, int min, int max) {
        while (true) {
            String value = promptNonBlank(label);
            if (value.length() >= min && value.length() <= max) {
                return value;
            }
            formatter.printError("Do dai hop le phai trong khoang " + min + " - " + max + " ky tu.");
        }
    }

    int promptPositiveInt(String label) {
        while (true) {
            try {
                int value = Integer.parseInt(prompt(label));
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            formatter.printError("Gia tri phai la so nguyen duong.");
        }
    }

    int promptNonNegativeInt(String label) {
        while (true) {
            try {
                int value = Integer.parseInt(prompt(label));
                if (value >= 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            formatter.printError("Gia tri phai la so nguyen khong am.");
        }
    }

    double promptPositiveDouble(String label) {
        while (true) {
            try {
                double value = Double.parseDouble(prompt(label));
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            formatter.printError("Gia tri phai la so duong hop le.");
        }
    }

    boolean confirm(String label) {
        while (true) {
            String value = prompt(label + " (Y/N)");
            if ("Y".equalsIgnoreCase(value)) {
                return true;
            }
            if ("N".equalsIgnoreCase(value)) {
                return false;
            }
            formatter.printError("Vui long nhap Y hoac N.");
        }
    }

    String promptPasswordValid() {
        while (true) {
            String password = readPasswordMasked("Nhap mat khau");
            if (password.trim().length() < 4 || password.trim().length() > 100) {
                formatter.printError("Mat khau phai co do dai 4 - 100 ky tu.");
                continue;
            }
            String confirm = readPasswordMasked("Nhap lai mat khau");
            if (password.equals(confirm)) {
                return password;
            }
            formatter.printError("Mat khau nhap lai khong khop.");
        }
    }

    String promptPhoneNumber(String label) {
        while (true) {
            String phone = promptNonBlank(label);
            if (phone.matches("0\\d{9,10}")) {
                return phone;
            }
            formatter.printError("So dien thoai phai bat dau bang 0 va co 10 hoac 11 chu so.");
        }
    }

    String readPasswordMasked(String label) {
        Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword("%s: ", label);
            String password = chars == null ? "" : new String(chars);
            if (!password.isEmpty()) {
                System.out.println(repeat('*', password.length()));
            }
            return password;
        }
        return prompt(label);
    }

    int promptCategoryId() {
        while (true) {
            formatter.printMenu("1. Do an", "2. Do uong");
            int categoryId = promptPositiveInt("Chon loai");
            if (categoryId == 1 || categoryId == 2) {
                return categoryId;
            }
            formatter.printError("Loai mon chi duoc la 1 hoac 2.");
        }
    }

    String promptTableStatus() {
        while (true) {
            formatter.printMenu("1. Ban trong", "2. Dang phuc vu", "3. Da dat truoc");
            String choice = prompt("Chon trang thai");
            if ("1".equals(choice)) {
                return "EMPTY";
            }
            if ("2".equals(choice)) {
                return "OCCUPIED";
            }
            if ("3".equals(choice)) {
                return "RESERVED";
            }
            formatter.printError("Trang thai khong hop le.");
        }
    }

    String promptChefStatus() {
        while (true) {
            formatter.printMenu("1. PENDING", "2. COOKING", "3. READY", "4. SERVED");
            String choice = prompt("Chon trang thai mon");
            if ("1".equals(choice)) {
                return "PENDING";
            }
            if ("2".equals(choice)) {
                return "COOKING";
            }
            if ("3".equals(choice)) {
                return "READY";
            }
            if ("4".equals(choice)) {
                return "SERVED";
            }
            formatter.printError("Trang thai khong hop le.");
        }
    }

    void waitForEnter() {
        System.out.print("[Press Enter to continue...]");
        scanner.nextLine();
    }

    private String repeat(char c, int count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < count; i++) {
            builder.append(c);
        }
        return builder.toString();
    }
}
