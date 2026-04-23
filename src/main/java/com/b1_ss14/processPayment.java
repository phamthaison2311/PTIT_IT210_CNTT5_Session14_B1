package com.b1_ss14;

import jakarta.persistence.criteria.Order;
import jakarta.transaction.Transaction;
import org.hibernate.Session;

public void processPayment(Long orderId, Long walletId, double totalAmount) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction tx = null;

    try {
        tx = session.beginTransaction();
        Order order = session.get(Order.class, orderId);
        if (order == null) throw new Exception("Không tìm thấy đơn hàng");

        order.setStatus("PAID");
        session.update(order);
        if (true) throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");
        Wallet wallet = session.get(Wallet.class, walletId);
        if (wallet == null) throw new Exception("Không tìm thấy ví");

        if (wallet.getBalance() < totalAmount) {
            throw new Exception("Số dư ví không đủ!");
        }

        wallet.setBalance(wallet.getBalance() - totalAmount);
        session.update(wallet);
        tx.commit();
        System.out.println("Thanh toán thành công!");

    } catch (Exception e) {
        if (tx != null) {
            tx.rollback();
        }
        System.out.println("Lỗi hệ thống: " + e.getMessage() + ". Đã hoàn tác (Rollback) dữ liệu.");
    } finally {
        session.close();
    }
}