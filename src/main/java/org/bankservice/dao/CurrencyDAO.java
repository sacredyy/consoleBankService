package org.bankservice.dao;

import org.bankservice.entity.Currency;
import org.bankservice.entity.CurrencyType;

import java.util.Optional;
import jakarta.persistence.EntityTransaction;

public class CurrencyDAO extends AbstractDAO {
    public Optional<Currency> findRate(CurrencyType from, CurrencyType to) {
        return em.createQuery("select c from Currency c where c.fromCurrency = :from and c.toCurrency = :to", Currency.class)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultStream()
                .findFirst();
    }

    public void upsertRate(CurrencyType from, CurrencyType to, double rate) {
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Optional<Currency> existing = findRate(from, to);
            if (existing.isPresent()) {
                Currency c = existing.get();
                c.setRate(rate);
                em.merge(c);
            } else {
                Currency c = new Currency(from, to, rate);
                em.persist(c);
            }
            tx.commit();
        } catch (RuntimeException e) {
            tx.rollback();
        }
    }
}


