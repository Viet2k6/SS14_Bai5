package org.example.ss14_bai5.dao;

import org.example.ss14_bai5.model.Wallet;
import org.hibernate.Session;

public class WalletDAO {

    public Wallet findById(Session session, Long id) {
        return session.get(Wallet.class, id);
    }

    public void update(Session session, Wallet wallet) {
        session.update(wallet);
    }
}