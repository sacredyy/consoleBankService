package org.bankservice.dao;

import jakarta.persistence.EntityTransaction;
import jakarta.transaction.Transactional;
import org.bankservice.entity.Account;

import java.math.BigDecimal;
import java.util.*;

public class AccountDAO extends AbstractDAO{
    public AccountDAO(){}

    public boolean saveAccount (Account account){
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (account.getUser() != null && account.getUser().getId() != null) {
                account.setUser(em.getReference(org.bankservice.entity.User.class, account.getUser().getId()));
            }
            em.persist(account);
            em.flush();
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            tx.rollback();
            System.out.println("ERROR saving account: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public Account getAccountById(UUID id){
        return em.find(Account.class, id);
    }

    public List<Account> getAllAccountsByIdUser(UUID id){
        return em.createQuery("select y from Account y where y.user.id = :id", Account.class)
                .setParameter("id", id)
                .getResultList();
    }
    public boolean depositById(UUID id, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            int updated = em.createQuery("update Account x set x.balance = x.balance + :amount where x.id = :id")
                    .setParameter("id", id)
                    .setParameter("amount", amount)
                    .executeUpdate();
            tx.commit();
            return updated > 0;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            return false;
        }
    }

    public boolean withdrawById(UUID id, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            int updated = em.createQuery("update Account x set x.balance = x.balance - :amount where x.id = :id")
                    .setParameter("id", id)
                    .setParameter("amount", amount)
                    .executeUpdate();
            tx.commit();
            return updated > 0;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            return false;
        }
    }
    @Transactional
    public boolean transferToId(UUID fromId, UUID toId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            int debited = em.createQuery("update Account x set x.balance = x.balance - :amount where  x.id = :fromId")
                    .setParameter("amount", amount)
                    .setParameter("fromId", fromId)
                    .executeUpdate();
            int credited = em.createQuery("update Account x set x.balance = x.balance + :amount where x.id = :toId")
                    .setParameter("amount", amount)
                    .setParameter("toId", toId)
                    .executeUpdate();
            tx.commit();
            return debited > 0 && credited > 0;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            return false;
        }
    }
}
