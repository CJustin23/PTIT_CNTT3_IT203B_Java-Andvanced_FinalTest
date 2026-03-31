package service;

import dao.FoodDAO;
import model.FoodModel;

import java.util.List;

public class FoodService extends BaseDisplayService {
    private final FoodDAO foodDAO = new FoodDAO();

    public List<FoodModel> getAllFoods() {
        return foodDAO.findAllFoods();
    }

    public void showAllFoods() {
        printFoods(getAllFoods(), "DANH SÁCH THỰC ĐƠN");
    }

    public void showCustomerMenu() {
        showAllFoods();
    }

    public void searchFood(String keyword) {
        printFoods(foodDAO.searchFoods(keyword), "KẾT QUẢ TÌM KIẾM MÓN");
    }

    public String getFoodSummary(int id) {
        return toFoodSummary(foodDAO.findById(id));
    }

    public boolean addFood(String name, double price, int quantity, int categoryId) {
        return isValidText(name, 2, 100) && price > 0 && quantity >= 0
                && foodDAO.categoryExists(categoryId)
                && foodDAO.addFood(name, price, quantity, categoryId);
    }

    public boolean updateFood(int id, String name, double price, int quantity, int categoryId) {
        return foodDAO.findById(id) != null
                && isValidText(name, 2, 100)
                && price > 0
                && quantity >= 0
                && foodDAO.categoryExists(categoryId)
                && foodDAO.updateFood(id, name, price, quantity, categoryId);
    }

    public boolean deleteFood(int id) {
        return foodDAO.findById(id) != null && foodDAO.deleteFood(id);
    }

    private boolean isValidText(String value, int min, int max) {
        return value != null && !value.trim().isEmpty()
                && value.trim().length() >= min
                && value.trim().length() <= max;
    }
}
