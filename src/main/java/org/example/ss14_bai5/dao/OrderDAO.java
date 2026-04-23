package org.example.ss14_bai5.dao;

import org.example.ss14_bai5.model.Order;
import org.hibernate.Session;

public class OrderDAO {

    public void save(Session session, Order order) {
        session.save(order);
    }
}