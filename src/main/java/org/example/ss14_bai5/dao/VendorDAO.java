package org.example.ss14_bai5.dao;

import org.example.ss14_bai5.model.Vendor;
import org.hibernate.Session;
import java.util.List;

public class VendorDAO {
    public Vendor findById(Session session, Long id) {
        return session.get(Vendor.class, id);
    }

    public List<Vendor> findAll(Session session) {
        return session.createQuery("from Vendor", Vendor.class).list();
    }

    public void update(Session session, Vendor vendor) {
        session.update(vendor);
    }
}
