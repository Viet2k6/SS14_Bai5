package org.example.ss14_bai5.dao;

import org.example.ss14_bai5.model.Product;
import org.hibernate.Session;
import java.util.List;

public class ProductDAO {
    public Product findById(Session session, Long id) {
        return session.get(Product.class, id);
    }

    public List<Product> findAll(Session session) {
        return session.createQuery("from Product", Product.class).list();
    }

    public void update(Session session, Product product) {
        session.update(product);
    }
}
