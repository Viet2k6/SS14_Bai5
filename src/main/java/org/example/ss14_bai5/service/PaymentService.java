package org.example.ss14_bai5.service;

import org.example.ss14_bai5.dao.*;
import org.example.ss14_bai5.model.*;
import org.example.ss14_bai5.util.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.time.LocalDateTime;
import java.util.List;

public class PaymentService {
    private ProductDAO productDAO = new ProductDAO();
    private WalletDAO walletDAO = new WalletDAO();
    private OrderDAO orderDAO = new OrderDAO();

    public void deposit(Long walletId, double amount) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Wallet wallet = walletDAO.findById(session, walletId);
            if (wallet == null) throw new RuntimeException("Ví không tồn tại!");

            wallet.setBalance(wallet.getBalance() + amount);
            walletDAO.update(session, wallet);
            tx.commit();
            System.out.println("Nạp tiền thành công! Số dư mới: " + wallet.getBalance());
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    public List<Product> getAllProducts() {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            return productDAO.findAll(session);
        }
    }

    public void processPayment(Long walletId, List<OrderDetail> items) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        try {
            double total = 0;
            Order order = new Order(LocalDateTime.now(), 0.0, "PAID");

            for (OrderDetail item : items) {
                double itemTotal = processOrderItem(session, item);
                total += itemTotal;
                order.addOrderDetail(item);
            }

            Wallet wallet = walletDAO.findById(session, walletId);
            if (wallet == null) throw new RuntimeException("Ví không tồn tại!");
            if (wallet.getBalance() < total) throw new RuntimeException("Số dư ví không đủ! Cần: " + total);

            wallet.setBalance(wallet.getBalance() - total);
            walletDAO.update(session, wallet);

            order.setTotalAmount(total);
            orderDAO.save(session, order);

            tx.commit();
            System.out.println("THANH TOÁN THÀNH CÔNG! Đã lưu đơn hàng và cập nhật doanh thu các bên.");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("GIAO DỊCH THẤT BẠI (ROLLBACK): " + e.getMessage());
        } finally {
            session.close();
        }
    }

    private double processOrderItem(Session session, OrderDetail item) {
        Product p = productDAO.findById(session, item.getProduct().getId());

        if (p == null) throw new RuntimeException("Sản phẩm ID " + item.getProduct().getId() + " không tồn tại!");
        if (p.getStock() < item.getQuantity())
            throw new RuntimeException("Sản phẩm " + p.getName() + " hết hàng!");

        p.setStock(p.getStock() - item.getQuantity());
        productDAO.update(session, p);

        double itemTotal = item.getQuantity() * p.getPrice();

        Vendor vendor = p.getVendor();
        if (vendor != null) {
            vendor.setRevenue(vendor.getRevenue() + itemTotal);
            session.update(vendor);
        }

        item.setProduct(p);
        item.setPriceAtPurchase(p.getPrice());

        return itemTotal;
    }

    public void showRevenue() {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            List<Vendor> vendors = session.createQuery("from Vendor", Vendor.class).list();
            System.out.println("\n===== THỐNG KÊ DOANH THU VENDORS =====");
            for (Vendor v : vendors) {
                System.out.printf("Vendor: %-15s | Doanh thu hiện tại: %.2f\n", v.getName(), v.getRevenue());
            }
        }
    }

    public Wallet getWalletInfo(Long id) {
        try (Session session = HibernateUtils.getSessionFactory().openSession()) {
            return walletDAO.findById(session, id);
        }
    }
}
