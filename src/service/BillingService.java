package service;

import dao.OrderDAO;
import model.BillInfo;

import java.util.List;

public class BillingService extends BaseDisplayService {
    private final OrderDAO orderDAO = new OrderDAO();

    public void showPendingBills() {
        printBills(orderDAO.findPendingBills(), "HOA DON CHUA CHECKOUT");
    }

    public void showCustomerBills(String username) {
        List<BillInfo> bills = orderDAO.findPendingBillsByCustomer(username);
        printBills(bills, "HOA DON CUA BAN");
        if (!bills.isEmpty()) {
            double total = 0;
            for (BillInfo bill : bills) {
                total += bill.getAmount();
            }
            System.out.println("Tong tien tam tinh: " + (long) total);
            System.out.println("Thong tin: Khach hang chi duoc xem hoa don. Checkout do manager xu ly.");
        }
    }

    public boolean hasCustomerBills(String username) {
        return !orderDAO.findPendingBillsByCustomer(username).isEmpty();
    }

    public BillInfo calculateBillByTable(int tableId) {
        return orderDAO.calculateBillByTable(tableId);
    }

    public boolean checkoutTable(int tableId) {
        BillInfo bill = orderDAO.calculateBillByTable(tableId);
        return bill != null && bill.getAmount() > 0 && orderDAO.checkoutTable(tableId, bill.getAmount());
    }
}
