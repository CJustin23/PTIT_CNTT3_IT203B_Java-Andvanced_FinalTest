package presentation;

class ConsoleFormatter {
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[96m";
    private static final String GREEN = "\u001B[92m";
    private static final String RED = "\u001B[91m";
    private static final String YELLOW = "\u001B[93m";
    private static final String BLUE = "\u001B[94m";

    void printSystemHeader(String title) {
        System.out.println();
        printBanner();
        System.out.println(CYAN + center(title, 62) + RESET);
        System.out.println(BLUE + "══════════════════════════════════════════════════════════════" + RESET);
    }

    void printMenu(String... items) {
        for (String item : items) {
            boolean isBack = item.startsWith("0.") || item.toLowerCase().contains("quay lại")
                    || item.toLowerCase().contains("đăng xuất") || item.toLowerCase().contains("thoát");
            printMenuBox(item, isBack ? RED : GREEN);
        }
        System.out.println();
    }

    void printSection(String title) {
        System.out.println();
        System.out.println(BLUE + "▶ " + title + RESET);
    }

    void printSuccess(String message) {
        System.out.println(GREEN + "[THÀNH CÔNG] " + RESET + message);
    }

    void printError(String message) {
        System.out.println(RED + "[LỖI] " + RESET + message);
    }

    void printInfo(String message) {
        System.out.println(YELLOW + "[THÔNG TIN] " + RESET + message);
    }

    String promptPrefix() {
        return YELLOW + ">> ";
    }

    String promptSuffix() {
        return ": " + RESET;
    }

    private void printBanner() {
        System.out.println(CYAN + "███╗   ██╗██╗  ██╗ █████╗     ██╗  ██╗ █████╗ ███╗   ██╗ ██████╗     ████████╗      █████╗ ███╗   ██╗" + RESET);
        System.out.println(CYAN + "████╗  ██║██║  ██║██╔══██╗    ██║  ██║██╔══██╗████╗  ██║██╔════╝     ╚══██╔══╝     ██╔══██╗████╗  ██║" + RESET);
        System.out.println(CYAN + "██╔██╗ ██║███████║███████║    ███████║███████║██╔██╗ ██║██║  ███╗       ██║        ███████║██╔██╗ ██║" + RESET);
        System.out.println(CYAN + "██║╚██╗██║██╔══██║██╔══██║    ██╔══██║██╔══██║██║╚██╗██║██║   ██║       ██║        ██╔══██║██║╚██╗██║" + RESET);
        System.out.println(CYAN + "██║ ╚████║██║  ██║██║  ██║    ██║  ██║██║  ██║██║ ╚████║╚██████╔╝       ██║        ██║  ██║██║ ╚████║" + RESET);
        System.out.println(CYAN + "╚═╝  ╚═══╝╚═╝  ╚═╝╚═╝  ╚═╝    ╚═╝  ╚═╝╚═╝  ╚═╝╚═╝  ╚═══╝ ╚═════╝        ╚═╝   ██   ╚═╝  ╚═╝╚═╝  ╚═══╝" + RESET);
        System.out.println();
    }

    private void printMenuBox(String text, String color) {
        int width = 58;
        String content = center(text, width - 2);
        String border = color + "┌" + repeat('─', width) + "┐" + RESET;
        String middle = " " + color + content + RESET + " ";
        String bottom = color + "└" + repeat('─', width) + "┘" + RESET;
        System.out.println(border);
        System.out.println(middle);
        System.out.println(bottom);
    }

    private String center(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int leftPadding = (width - text.length()) / 2;
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < leftPadding; i++) {
            builder.append(' ');
        }
        builder.append(text);
        return builder.toString();
    }

    private String repeat(char c, int count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < count; i++) {
            builder.append(c);
        }
        return builder.toString();
    }
}
