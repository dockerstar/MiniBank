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
        this.accountProperties=accountProperties;
    }
    public Account createAccountToUser(Integer userId) {
        User user = userService.findById(userId);
        if (!(user==null)) {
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
        Account accountSource = accountMap.get(idSource);
        Account accountTarget = accountMap.get(idTarget);
        if(!(accountSource.getMoneyAmount() == 0 && accountSource.getMoneyAmount() < amount)) {
            if (accountSource.getUserId() != accountTarget.getUserId() ){
                Double amountTransferInComission = amount + (amount*accountProperties.getTransferCommission());
                accountSource.setMoneyAmount((accountSource.getMoneyAmount() - amountTransferInComission));
                accountMap.replace(idSource, accountSource);
            } else {
                accountSource.setMoneyAmount(accountSource.getMoneyAmount() - amount);
                accountMap.replace(idSource, accountSource);
            }

        } else {
            System.out.println("На балансе недостаточно средств");
        }
        accountTarget.setMoneyAmount(accountTarget.getMoneyAmount() + amount);
        accountMap.replace(idTarget, accountTarget);
        System.out.println("accountSource: "+accountSource);
        System.out.println("accountTarget: "+accountTarget);
    }

    public void withdrawalAmountToAccount(Integer accountId, Double amount) {
        Account account = accountMap.get(accountId);
        if (account.getMoneyAmount() < amount) {
            System.out.println("Баланс меньше требуемой суммы");
        } else {
            account.setMoneyAmount(account.getMoneyAmount()-amount);
            accountMap.replace(accountId, account);
        }
    }

    public void replenishmentAmountToAccount(Integer accountId, Double amount) {
        Account account = accountMap.get(accountId);
        account.setMoneyAmount(account.getMoneyAmount()+amount);
        accountMap.replace(accountId, account);
        System.out.println(account);
    }

    public void closeAccount(Integer accountId) {
        Account account = accountMap.get(accountId);
        User user = userService.findById(account.getUserId());
        List<Account> accountList = user.getAccountList();
        accountList.remove(account);
        accountMap.remove(accountId);
        System.out.println("Удален аккаунт "+ accountId+" у пользователя " + account.getUserId());
    }
}
