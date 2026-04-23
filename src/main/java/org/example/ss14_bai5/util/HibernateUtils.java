package org.example.ss14_bai5.util;

import lombok.Getter;
import org.example.ss14_bai5.model.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.cfg.Environment;

import java.util.Properties;

public class HibernateUtils {
    @Getter
    private static final SessionFactory sessionFactory;

    static {
        try {
            Configuration configuration = new Configuration();

            Properties settings = new Properties();
            settings.put(Environment.DRIVER, "com.mysql.cj.jdbc.Driver");
            settings.put(Environment.URL, "jdbc:mysql://localhost:3306/ss14_bai5?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true");
            settings.put(Environment.USER, "root");
            settings.put(Environment.PASS, "Viet2006**");
            settings.put(Environment.DIALECT, "org.hibernate.dialect.MySQL8Dialect");

            settings.put(Environment.SHOW_SQL, "true");
            settings.put(Environment.FORMAT_SQL, "true");
            settings.put(Environment.HBM2DDL_AUTO, "update");

            configuration.setProperties(settings);
            configuration.addAnnotatedClass(Order.class);
            configuration.addAnnotatedClass(OrderDetail.class);
            configuration.addAnnotatedClass(Product.class);
            configuration.addAnnotatedClass(Vendor.class);
            configuration.addAnnotatedClass(Wallet.class);

            sessionFactory = configuration.buildSessionFactory();
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Lỗi khởi tạo SessionFactory: " + e.getMessage());
        }
    }
}
