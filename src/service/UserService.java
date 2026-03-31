package service;

import dao.UserDAO;
import model.UserModel;

public class UserService extends BaseDisplayService {
    private final UserDAO userDAO = new UserDAO();

    public void showAllUsers() {
        printUsers(userDAO.findAllUsers(), "DANH SÁCH NGƯỜI DÙNG");
    }

    public boolean createChefAccount(String fullName, String username, String password) {
        return isValidText(fullName, 2, 100)
                && isValidText(username, 4, 50)
                && isValidText(password, 4, 100)
                && !userDAO.usernameExists(username)
                && userDAO.createUser(username, password, fullName, "CHEF");
    }

    public String getUserSummary(String username) {
        return toUserSummary(userDAO.findByUsername(username));
    }

    public boolean disableUser(String username) {
        UserModel user = userDAO.findByUsername(username);
        if (user == null) {
            return false;
        }
        if ("MANAGER".equalsIgnoreCase(user.getRole())
                && "ACTIVE".equalsIgnoreCase(user.getStatus())
                && userDAO.countActiveManagers() <= 1) {
            return false;
        }
        return userDAO.disableUser(username);
    }

    private boolean isValidText(String value, int min, int max) {
        return value != null && !value.trim().isEmpty()
                && value.trim().length() >= min
                && value.trim().length() <= max;
    }
}
