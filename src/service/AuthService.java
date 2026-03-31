package service;

import dao.UserDAO;
import model.AuthUser;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public AuthUser login(String username, String password) {
        return userDAO.login(username, password);
    }

    public boolean registerCustomer(String fullName, String phone, String username, String password) {
        return isValidText(fullName, 2, 100)
                && isValidPhone(phone)
                && isValidText(username, 4, 50)
                && isValidText(password, 4, 100)
                && !userDAO.usernameExists(username)
                && userDAO.createCustomer(username, password, fullName, phone);
    }

    public boolean usernameExists(String username) {
        return userDAO.usernameExists(username);
    }

    private boolean isValidText(String value, int min, int max) {
        return value != null && !value.trim().isEmpty()
                && value.trim().length() >= min
                && value.trim().length() <= max;
    }

    private boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        return phone.trim().matches("0\\d{9,10}");
    }
}
