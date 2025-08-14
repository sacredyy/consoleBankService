package org.bankservice.service;

import org.bankservice.dao.AccountDAO;
import org.bankservice.dao.CurrencyDAO;
import org.bankservice.dao.UserDAO;
import org.bankservice.entity.Account;
import org.bankservice.entity.Currency;
import org.bankservice.entity.CurrencyType;
import org.bankservice.entity.User;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

public class AccountService {
    AccountDAO aDAO = new AccountDAO();
    UserDAO uDAO = new UserDAO();
    CurrencyDAO cDAO = new CurrencyDAO();
    TransactionService tService = new TransactionService();

    public void createAccount(CurrencyType currencyType, User user){
        if (currencyType == null || user == null || user.getId() == null) {
            throw new IllegalArgumentException("invalid args");
        }
        if (uDAO.getUserById(user.getId()).isEmpty()) {
            throw new IllegalArgumentException("user not found");
        }
        if (aDAO.getAllAccountsByIdUser(user.getId())
                .stream()
                .anyMatch(a -> a.getCurrency() == currencyType)) {
            throw new IllegalStateException("account already exists for currency");
        }
        Account newAccount = new Account(BigDecimal.ZERO, currencyType);
        newAccount.setUser(user);
        boolean saved = aDAO.saveAccount(newAccount);
        if (!saved) {
            throw new IllegalStateException("account not saved");
        }
        System.out.println("Account created successfully");
    }

    public List<Account> getAllAccountsByUserId(User user){
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("invalid args");
        }
        return aDAO.getAllAccountsByIdUser(user.getId());
    }

    public Account findById(UUID accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("invalid args");
        }
        return aDAO.getAccountById(accountId);
    }

    public BigDecimal getBalance(UUID accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("invalid args");
        }
        Account acc = aDAO.getAccountById(accountId);
        if (acc == null) {
            throw new IllegalArgumentException("account not found");
        }
        return acc.getBalance();
    }

    public boolean deposit (Account account, BigDecimal amount){
        if (account == null || amount == null) {
            throw new IllegalArgumentException("invalid args");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        boolean ok = aDAO.depositById(account.getId(), amount);
        if (ok) {
            tService.recordDeposit(account, amount);
        }
        return ok;
    }

    public boolean withdraw(Account account, BigDecimal amount) {
        if (account == null || amount == null) {
            throw new IllegalArgumentException("invalid args");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (amount.compareTo(account.getBalance()) > 0) {
            return false;
        }
        boolean ok = aDAO.withdrawById(account.getId(), amount);
        if (ok) {
            tService.recordWithdraw(account, amount);
        }
        return ok;
    }

    public boolean transfer(Account from, Account to, BigDecimal amount) {
        if (from == null || to == null || amount == null) {
            throw new IllegalArgumentException("invalid args");
        }
        if (from.getId() == null || to.getId() == null) {
            throw new IllegalArgumentException("invalid args");
        }
        if (from.getId().equals(to.getId())) {
            throw new IllegalArgumentException("same account");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (from.getCurrency() == to.getCurrency()) {
            if (amount.compareTo(from.getBalance()) > 0) {
                return false;
            }
            boolean ok = aDAO.transferToId(from.getId(), to.getId(), amount);
            if (ok) {
                tService.recordTransfer(from, to, amount, false);
            }
            return ok;
        }

        if (amount.compareTo(from.getBalance()) > 0) {
            return false;
        }

        var rateOpt = cDAO.findRate(from.getCurrency(), to.getCurrency());
        if (rateOpt.isEmpty()) {
            return false;
        }
        Currency rate = rateOpt.get();
        BigDecimal converted = amount.multiply(BigDecimal.valueOf(rate.getRate()))
                .setScale(2, RoundingMode.HALF_UP);

        boolean debitOk = aDAO.withdrawById(from.getId(), amount);
        if (!debitOk) {
            return false;
        }
        boolean creditOk = aDAO.depositById(to.getId(), converted);
        if (!creditOk) {
            aDAO.depositById(from.getId(), amount);
            return false;
        }
        tService.recordTransfer(from, to, amount, true);
        return true;
    }
}
