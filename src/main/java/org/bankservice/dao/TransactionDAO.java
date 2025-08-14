package org.bankservice.dao;

import jakarta.persistence.EntityTransaction;
import org.bankservice.entity.Transaction;

import java.util.List;
import java.util.UUID;

public class TransactionDAO extends AbstractDAO{
    public void save(Transaction transaction) {
        EntityTransaction tx = em.getTransaction();
         try{
             tx.begin();
             em.persist(transaction);
             tx.commit();
         } catch (Exception e) {
             tx.rollback();
         }
    }

    public Transaction findById(UUID id) {
        return em.find(Transaction.class, id);
    }

    public List<Transaction> findAllById(UUID id) {
        return em.createQuery("select x from Transaction x where x.id = :id", Transaction.class)
                .setParameter("id", id)
                .getResultList();
    }

    public List<Transaction> findAllByAccountId(UUID accountId) {
        return em.createQuery(
                "select x from Transaction x where x.fromAccount.id = :id or x.toAccount.id = :id",
                Transaction.class)
                .setParameter("id", accountId)
                .getResultList();
    }
}
