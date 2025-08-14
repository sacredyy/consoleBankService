package org.bankservice;

import org.bankservice.dao.CurrencyDAO;
import org.bankservice.entity.*;
import org.bankservice.service.AccountService;
import org.bankservice.service.TransactionService;
import org.bankservice.service.UserService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class App {
    private static final Scanner SC = new Scanner(System.in);

    private static final UserService userService = new UserService();
    private static final AccountService accountService = new AccountService();
    private static final TransactionService transactionService = new TransactionService();
    private static final CurrencyDAO currencyDAO = new CurrencyDAO();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            System.out.println("======================");
            System.out.println("1. Создать пользователя");
            System.out.println("2. Показать всех пользователей");
            System.out.println("3. Создать счет пользователю");
            System.out.println("4. Показать счета пользователя");
            System.out.println("5. Пополнить счет");
            System.out.println("6. Снять со счета");
            System.out.println("7. Перевод между счетами");
            System.out.println("8. Установить/обновить курс валют");
            System.out.println("9. Показать транзакции счета");
            System.out.println("0. Выход");
            System.out.print("Выбор: ");
            String choice = SC.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        createUser();
                        break;
                    case "2":
                        listUsers();
                        break;
                    case "3":
                        createAccount();
                        break;
                    case "4":
                        listUserAccounts();
                        break;
                    case "5":
                        deposit();
                        break;
                    case "6":
                        withdraw();
                        break;
                    case "7":
                        transfer();
                        break;
                    case "8":
                        upsertRate();
                        break;
                    case "9":
                        listAccountTransactions();
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Неверный выбор");
                }
            } catch (RuntimeException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
        System.out.println("Выход...");
    }

    private static void createUser() {
        System.out.print("Имя: ");
        String first = SC.nextLine().trim();
        System.out.print("Фамилия: ");
        String last = SC.nextLine().trim();
        System.out.print("Email: ");
        String email = SC.nextLine().trim();
        System.out.print("Телефон: ");
        Long phone = Long.parseLong(SC.nextLine().trim());
        User u = new User(first, last, email, phone);
        userService.create(u);
        System.out.println("Создан пользователь: " + u.getId());
    }

    private static void listUsers() {
        List<User> users = userService.findAll();
        if (users.isEmpty()) {
            System.out.println("Пусто");
            return;
        }
        users.forEach(System.out::println);
    }

    private static void createAccount() {
        UUID userId = readUUID("ID пользователя");
        User user = userService.findById(userId).orElse(null);
        if (user == null) {
            System.out.println("Пользователь не найден");
            return;
        }
        CurrencyType currency = readCurrency();
        accountService.createAccount(currency, user);
        System.out.println("Счет создан");
    }

    private static void listUserAccounts() {
        UUID userId = readUUID("ID пользователя");
        User user = userService.findById(userId).orElse(null);
        if (user == null) {
            System.out.println("Пользователь не найден");
            return;
        }
        List<Account> accounts = accountService.getAllAccountsByUserId(user);
        if (accounts.isEmpty()) {
            System.out.println("Счетов нет");
            return;
        }
        accounts.forEach(a -> System.out.println(a.getId() + " " + a.getCurrency() + " " + a.getBalance()));
    }

    private static void deposit() {
        UUID accountId = readUUID("ID счета");
        Account acc = accountService.findById(accountId);
        if (acc == null) {
            System.out.println("Счет не найден");
            return;
        }
        BigDecimal amount = readAmount();
        boolean ok = accountService.deposit(acc, amount);
        System.out.println(ok ? "Ок" : "Ошибка");
    }

    private static void withdraw() {
        UUID accountId = readUUID("ID счета");
        Account acc = accountService.findById(accountId);
        if (acc == null) {
            System.out.println("Счет не найден");
            return;
        }
        BigDecimal amount = readAmount();
        boolean ok = accountService.withdraw(acc, amount);
        System.out.println(ok ? "Ок" : "Ошибка");
    }

    private static void transfer() {
        System.out.println("Отправитель:");
        UUID fromId = readUUID("ID счета");
        Account from = accountService.findById(fromId);
        if (from == null) {
            System.out.println("Счет не найден");
            return;
        }
        System.out.println("Получатель:");
        UUID toId = readUUID("ID счета");
        Account to = accountService.findById(toId);
        if (to == null) {
            System.out.println("Счет не найден");
            return;
        }
        BigDecimal amount = readAmount();
        boolean ok = accountService.transfer(from, to, amount);
        System.out.println(ok ? "Ок" : "Ошибка");
    }

    private static void upsertRate() {
        System.out.println("Из валюты:");
        CurrencyType from = readCurrency();
        System.out.println("В валюту:");
        CurrencyType to = readCurrency();
        System.out.print("Курс: ");
        double rate = Double.parseDouble(SC.nextLine().trim());
        currencyDAO.upsertRate(from, to, rate);
        System.out.println("Курс сохранен");
    }

    private static void listAccountTransactions() {
        UUID accountId = readUUID("ID счета");
        List<Transaction> list = transactionService.findAllByAccountId(accountId);
        if (list.isEmpty()) {
            System.out.println("Нет транзакций");
            return;
        }
        list.forEach(System.out::println);
    }

    private static UUID readUUID(String label) {
        System.out.print(label + ": ");
        return UUID.fromString(SC.nextLine().trim());
    }

    private static BigDecimal readAmount() {
        System.out.print("Сумма: ");
        return new BigDecimal(SC.nextLine().trim());
    }

    private static CurrencyType readCurrency() {
        System.out.println("Выберите валюту: 1-USD, 2-EUR, 3-UAH");
        String c = SC.nextLine().trim();
        switch (c) {
            case "1":
                return CurrencyType.USD;
            case "2":
                return CurrencyType.EUR;
            case "3":
                return CurrencyType.UAH;
            default:
                throw new IllegalArgumentException("неверная валюта");
        }
    }
}
