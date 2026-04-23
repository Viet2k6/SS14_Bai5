package org.example.ss14_bai5;

import org.example.ss14_bai5.model.OrderDetail;
import org.example.ss14_bai5.model.Product;
import org.example.ss14_bai5.model.Wallet;
import org.example.ss14_bai5.service.PaymentService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final PaymentService service = new PaymentService();
    private static final Long DEFAULT_WALLET_ID = 1L;

    public static void main(String[] args) {
        while (true) {
            try {
                showMenu();
                String choiceStr = sc.nextLine();
                int choice = Integer.parseInt(choiceStr);

                switch (choice) {
                    case 1:
                        handleDeposit();
                        break;
                    case 2:
                        handleShowProducts();
                        break;
                    case 3:
                        handlePayment();
                        break;
                    case 4:
                        service.showRevenue();
                        break;
                    case 0:
                        System.out.println("Đã thoát chương trình. Tạm biệt!");
                        return;
                    default:
                        System.out.println("Lựa chọn không hợp lệ (0-4).");
                }
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Vui lòng chỉ nhập số, không nhập ký tự chữ.");
            } catch (Exception e) {
                System.out.println("Lỗi không xác định: " + e.getMessage());
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n================ RIKKEI MALL ================");
        Wallet wallet = service.getWalletInfo(DEFAULT_WALLET_ID);
        double balance = (wallet != null) ? wallet.getBalance() : 0.0;
        System.out.printf("Số dư ví hiện tại: %.2f\n", balance);
        System.out.println("---------------------------------------------");
        System.out.println("1. Nạp tiền vào ví");
        System.out.println("2. Xem danh sách sản phẩm & kho");
        System.out.println("3. Thanh toán đơn hàng đa bên (Multi-party)");
        System.out.println("4. Thống kê doanh thu Vendors");
        System.out.println("0. Thoát");
        System.out.print("Chọn chức năng: ");
    }

    private static void handleDeposit() {
        System.out.print("Nhập số tiền cần nạp: ");
        double amount = Double.parseDouble(sc.nextLine());
        if (amount <= 0) {
            System.out.println("!!! Số tiền nạp phải lớn hơn 0.");
            return;
        }
        service.deposit(DEFAULT_WALLET_ID, amount);
    }

    private static void handleShowProducts() {
        List<Product> products = service.getAllProducts();
        System.out.println("\n===== DANH SÁCH SẢN PHẨM =====");
        System.out.printf("%-5s | %-15s | %-10s | %-10s | %-15s\n", "ID", "Tên", "Giá", "Kho", "Nhà cung cấp");
        for (Product p : products) {
            String vendorName = (p.getVendor() != null) ? p.getVendor().getName() : "N/A";
            System.out.printf("%-5d | %-15s | %-10.2f | %-10d | %-15s\n", 
                p.getId(), p.getName(), p.getPrice(), p.getStock(), vendorName);
        }
    }

    private static void handlePayment() {
        List<OrderDetail> items = new ArrayList<>();
        while (true) {
            System.out.print("Nhập productId (hoặc 0 để kết thúc chọn): ");
            Long pid = Long.parseLong(sc.nextLine());
            if (pid == 0) break;
            if (pid < 0) {
                System.out.println("ID sản phẩm không hợp lệ.");
                continue;
            }

            System.out.print("Nhập số lượng: ");
            int qty = Integer.parseInt(sc.nextLine());
            if (qty <= 0) {
                System.out.println("Số lượng phải lớn hơn 0.");
                continue;
            }

            Product dummyProduct = new Product();
            dummyProduct.setId(pid);
            items.add(new OrderDetail(dummyProduct, qty, 0.0));
            System.out.println("-Đã thêm vào giỏ hàng.");
        }

        if (!items.isEmpty()) {
            System.out.println("Đang xử lý giao dịch...");
            service.processPayment(DEFAULT_WALLET_ID, items);
        } else {
            System.out.println("Giỏ hàng trống.");
        }
    }
}
