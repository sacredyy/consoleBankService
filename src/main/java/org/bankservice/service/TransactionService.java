package org.bankservice.service;

import org.bankservice.dao.TransactionDAO;
import org.bankservice.entity.Account;
import org.bankservice.entity.Transaction;
import org.bankservice.entity.TransactionType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class TransactionService {
    private final TransactionDAO transactionDAO = new TransactionDAO();

    public void recordDeposit(Account to, BigDecimal amount) {
        if (to == null || amount == null) {
            throw new IllegalArgumentException("invalid args");
        }
        Transaction t = new Transaction(amount, to.getCurrency(), TransactionType.DEPOSIT, null, to, to.getUser());
        transactionDAO.save(t);
    }

    public void recordWithdraw(Account from, BigDecimal amount) {
        if (from == null || amount == null) {
            throw new IllegalArgumentException("invalid args");
        }
        Transaction t = new Transaction(amount, from.getCurrency(), TransactionType.WITHDRAW, from, null, from.getUser());
        transactionDAO.save(t);
    }

    public void recordTransfer(Account from, Account to, BigDecimal amount, boolean converted) {
        if (from == null || to == null || amount == null) {
            throw new IllegalArgumentException("invalid args");
        }
        Transaction t = new Transaction(amount, from.getCurrency(), TransactionType.TRANSFER, from, to, from.getUser());
        transactionDAO.save(t);
    }

    public Transaction findById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("id is null");
        }
        return transactionDAO.findById(id);
    }

    public List<Transaction> findAllByAccountId(UUID accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("id is null");
        }
        return transactionDAO.findAllByAccountId(accountId);
    }
}


