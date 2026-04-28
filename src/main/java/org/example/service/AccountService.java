package org.example.service;

import org.example.config.AccountProperties;
import org.example.model.Account;
import org.example.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AccountService {
    Map<Integer, Account> accountMap = new HashMap<>();
    private int count = 0;
    private final AccountProperties accountProperties;
    private final UserService userService;

    AccountService(UserService userService, AccountProperties accountProperties) {
        this.userService = userService;
        this.accountProperties = accountProperties;
    }

    public Account createAccountToUser(Integer userId) {
        User user = userService.findById(userId);
        if (!(user == null)) {
            Account account = new Account(count, user.getId(), accountProperties.getAmount());
            accountMap.put(count, account);
            List<Account> accountList = user.getAccountList();
            accountList.add(account);
            System.out.println(account);
            count++;
            return account;
        } else {
            System.out.println("Такого юзера нет");
        }
        return null;
    }

    public void transferBetweenAccount(Integer idSource, Integer idTarget, Double amount) {
        if (accountMap.containsKey(idSource) && accountMap.containsKey(idTarget)) {
            Account accountSource = accountMap.get(idSource);
            Account accountTarget = accountMap.get(idTarget);
            if (!(accountSource.getMoneyAmount() < amount)) {
                if (accountSource.getUserId() != accountTarget.getUserId()) {
                    Double amountTransferInComission = amount + (amount * accountProperties.getTransferCommission());
                    accountSource.setMoneyAmount((accountSource.getMoneyAmount() - amountTransferInComission));
                    accountTarget.setMoneyAmount(accountTarget.getMoneyAmount()+amount);
                    accountMap.replace(idSource, accountSource);
                    accountMap.replace(idTarget, accountTarget);
                    System.out.println("Деньги переведены с счета %s на счет %s успешно в размере %s.\n Комиссия с перевода составила %s"
                            .formatted(idSource, idTarget, amount, amount * accountProperties.getTransferCommission()));
                } else {
                    accountSource.setMoneyAmount(accountSource.getMoneyAmount() - amount);
                    accountTarget.setMoneyAmount(accountTarget.getMoneyAmount()+amount);
                    accountMap.replace(idSource, accountSource);
                    accountMap.replace(idTarget, accountTarget);
                    System.out.println("Деньги переведены с счета %s на счет %s успешно в размере %s.\n Комиссия между своими счетами не берется."
                            .formatted(idSource, idTarget, amount));
                }
            } else {
                System.out.println("На счету " + idSource + " недостаточно средств");
                System.out.println("На счете: %s, а вы хотите перевести: %s".formatted(accountSource.getMoneyAmount(), amount));
            }
        }
    }

    public void withdrawalAmountToAccount(Integer accountId, Double amount) {
        if (accountMap.containsKey(accountId)) {
            Account account = accountMap.get(accountId);
            if (account.getMoneyAmount() < amount) {
                System.out.println("Баланс меньше требуемой суммы");
            } else {
                account.setMoneyAmount(account.getMoneyAmount() - amount);
                accountMap.replace(accountId, account);
                System.out.println(account);
            }
        } else {
            System.out.println("Аккаунта с данным id нет");
            System.out.println("Актуальные счета в базе:\n" + accountMap.values().toString());
        }
    }

    public void replenishmentAmountToAccount(Integer accountId, Double amount) {
        if (accountMap.containsKey(accountId)) {
            Account account = accountMap.get(accountId);
            account.setMoneyAmount(account.getMoneyAmount() + amount);
            accountMap.replace(accountId, account);
            System.out.println(account);
        } else {
            System.out.println("Аккаунта с данным id нет");
            System.out.println("Актуальные счета в базе:\n" + accountMap.values().toString());
        }
    }

    public void closeAccount(Integer accountId) {
        if (accountMap.containsKey(accountId)) {
            Account account = accountMap.get(accountId);
            User user = userService.findById(account.getUserId());
            List<Account> accountList = user.getAccountList();
            Double amountDeleteAccount = account.getMoneyAmount();
            accountList.remove(account);
            accountMap.remove(accountId);
            if (!accountList.isEmpty()) {
                accountList.getFirst().setMoneyAmount(accountList.getFirst().getMoneyAmount() + amountDeleteAccount);
                System.out.println("Удален аккаунт " + accountId + " у пользователя " + account.getUserId());
                System.out.println("Остаток средств с " + accountId + " в размере " + amountDeleteAccount + " переведен на счет " + accountList.getFirst().getId());
            } else {
                System.out.println("Удален аккаунт " + accountId + " у пользователя " + account.getUserId());
            }
        } else {
            System.out.println("Аккаунта с данным id нет");
            System.out.println("Актуальные счета в базе:\n" + accountMap.values().toString());
        }
    }
}
