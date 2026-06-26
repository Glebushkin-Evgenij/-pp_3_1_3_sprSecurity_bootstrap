package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.repository.UserRepository;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;


    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }


    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + id));
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public void saveUser(User user, String[] rolesArray) {
        // Безопасная обработка null: если rolesArray == null, считаем, что ролей нет
        Set<Role> roles = Optional.ofNullable(rolesArray)
                .map(arr -> Arrays.stream(arr)
                        .map(roleName -> roleRepository.findByRole(roleName))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .orElseGet(HashSet::new);

        user.setRoles(roles);

        // Для нового пользователя (id == null) сохраняем с ролями
        if (user.getId() == null) {
            userRepository.save(user);
        } else {
            // Для обновления: сохраняем пользователя с новыми ролями
            userRepository.save(user);
        }
    }


    @Override
    @Transactional
    public void updateUser(User oldUser, User newUser, String[] selectedRoles) {
        Optional<User> oUser = Optional.of(newUser);
        oUser.get().setPassword(oldUser.getPassword());
        oUser.get().setEmail(oldUser.getEmail());
        oUser.get().setUsername(oldUser.getUsername());
        oUser.get().setFirstName(oldUser.getFirstName());
        oUser.get().setLastName(oldUser.getLastName());
        oUser.get().setAge(oldUser.getAge());
        Set<Role> roles = new HashSet<>();
        Arrays.stream(selectedRoles)
                .forEach(x -> roles.add(roleRepository.findByRole(x)));
        oUser.get().setRoles(roles);
        userRepository.save(oUser.get());
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public User getUserByUsername(String name) {
        return userRepository.getUserByUsername(name);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.getUserByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException(String.format("User for '%s' not exists ", username));
        }
        return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), user.getAuthorities());
    }
}
