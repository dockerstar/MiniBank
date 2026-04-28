package org.example.console;

import org.example.model.User;
import org.example.service.AccountService;
import org.example.service.UserService;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class ConsoleListener {
    private final UserService userService;
    private final AccountService accountService;


    Scanner scanner = new Scanner(System.in);

    public ConsoleListener(UserService userService, AccountService accountService) {
        this.userService = userService;
        this.accountService = accountService;
    }

    public void startMiniBank() {
        System.out.println("""
                MiniBank started. Type EXIT to stop.
                Available commands: USER_CREATE, SHOW_ALL_USERS, ACCOUNT_CREATE,
                ACCOUNT_DEPOSIT, ACCOUNT_WITHDRAW, ACCOUNT_TRANSFER, ACCOUNT_CLOSE, EXIT
                """);
        System.out.print("Enter command: ");

        String command = scanner.nextLine();
        while (!command.equals("EXIT")) {
            switch (command) {
                case "USER_CREATE" -> {
                    System.out.println("Enter login ");
                    String login = scanner.nextLine();
                    User user = userService.save(login);
                    accountService.createAccountToUser(user.getId());
                    System.out.println(user);
                }
                case "SHOW_ALL_USERS" -> {
                    userService.findAll();
                }
                case "ACCOUNT_CREATE" -> {
                    System.out.println("Enter user id: ");
                    Integer userId = scanner.nextInt();
                    accountService.createAccountToUser(userId);
                }
                case "ACCOUNT_DEPOSIT" -> {
                    System.out.println("Enter account id: ");
                    Integer accountId = scanner.nextInt();
                    System.out.println("Enter amount deposit: ");
                    Double amount = scanner.nextDouble();
                    if(amount>0) {
                        accountService.replenishmentAmountToAccount(accountId, amount);
                    } else {
                        System.out.println("Amount не может быть отрицательным");
                    }
                }
                case "ACCOUNT_WITHDRAW" -> {
                    System.out.println("Enter account id: ");
                    Integer accountId = scanner.nextInt();
                    System.out.println("Enter amount withdraw: ");
                    Double amount = scanner.nextDouble();
                    if(amount>0) {
                        accountService.withdrawalAmountToAccount(accountId, amount);
                    } else {
                        System.out.println("Amount не может быть отрицательным");
                    }
                }
                case "ACCOUNT_TRANSFER" -> {
                    System.out.println("Enter account id source: ");
                    Integer accountIdSorce = scanner.nextInt();
                    System.out.println("Enter account id target: ");
                    Integer accountIdTarget = scanner.nextInt();
                    System.out.println("Enter amount: ");
                    Double amount = scanner.nextDouble();
                    if(amount>0) {
                        accountService.transferBetweenAccount(accountIdSorce, accountIdTarget, amount);
                    } else {
                        System.out.println("Amount не может быть отрицательным");
                    }
                }
                case "ACCOUNT_CLOSE" -> {
                    System.out.println("Enter account id: ");
                    Integer accountId = scanner.nextInt();
                    accountService.closeAccount(accountId);
                }
            }
            System.out.print("Enter command: ");
            command = scanner.nextLine();
        }

    }
}
