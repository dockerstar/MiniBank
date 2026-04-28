package org.example.service;

import org.example.config.AccountProperties;
import org.example.model.Account;
import org.example.model.User;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class UserService {
    Map<Integer, User> userMap = new HashMap<>();
    private int count = 0;

    public UserService() {
    }

    public User save(String login) {
        User user = new User(count, login);
        userMap.put(count, user);
        count++;
        return user;
    }

    public User findById(Integer userId) {
        try {
            if(userMap.containsKey(userId)) {
                return userMap.get(userId);
            }
        } catch (NullPointerException e) {
            System.out.println("Нет такого юзера " + e);
        }
        return null;
    }

    public void findAll() {
        System.out.println(userMap.values().stream().toList());
    }

}
