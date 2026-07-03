package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.core.userdetails.UserDetailsService;
import ru.kata.spring.boot_security.demo.model.User;

import java.util.List;

public interface UserService extends UserDetailsService {
    User findById(Long id);
    List<User> findAll();
    User getUserByUsername(String username);
    void saveUser(User user, String[] selectedRoles);
    void updateUser(User oldUser, User newUser, String[] selectedRoles);
    void deleteById(Long id);
    List<UserView> findAllView();
}
