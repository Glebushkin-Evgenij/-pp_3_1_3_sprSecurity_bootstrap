package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.core.userdetails.UserDetails;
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
    private final BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + id));
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }


    @Override
    @Transactional(readOnly = true)
    public List<UserView> findAllView() {
        return userRepository.findAll().stream().map(u -> {
            Byte ageByte = (u.getAge() != null) ? u.getAge().byteValue() : null;
            Set<Role> roles = (u.getRoles() != null) ? u.getRoles() : Set.of();
            String rolesString = roles.stream()
                    .map(Role::getRole)
                    .collect(Collectors.joining(", "));

            return new UserView(
                    u.getId(),
                    u.getUsername(),
                    u.getFirstName(),
                    u.getLastName(),
                    ageByte,
                    u.getEmail(),
                    rolesString
            );
        }).toList();
    }

    @Override
    @Transactional
    public void saveUser(User user, String[] rolesArray) {
        Set<Role> roles = Optional.ofNullable(rolesArray)
                .map(arr -> Arrays.stream(arr)
                        .map(roleName -> roleRepository.findByRole(roleName))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .orElseGet(HashSet::new);
        user.setRoles(roles);

        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            String encodedPassword = passwordEncoder.encode(user.getPassword());
            user.setPassword(encodedPassword);
        } else if (user.getId() == null) {
            throw new IllegalArgumentException("Password is required for creating a new user");
        }

        userRepository.save(user);
    }

    @Override
    @Transactional
    public void updateUser(User existingUser, User updatedUser, String[] selectedRoles) {
        existingUser.setUsername(updatedUser.getUsername());
        existingUser.setFirstName(updatedUser.getFirstName());
        existingUser.setLastName(updatedUser.getLastName());
        existingUser.setAge(updatedUser.getAge());
        existingUser.setEmail(updatedUser.getEmail());

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
            String encodedPassword = passwordEncoder.encode(updatedUser.getPassword());
            existingUser.setPassword(encodedPassword);
        }

        if (selectedRoles != null && selectedRoles.length > 0) {
            Set<Role> roles = Arrays.stream(selectedRoles)
                    .map(roleName -> roleRepository.findByRole(roleName))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            existingUser.setRoles(roles);
        }

        userRepository.save(existingUser);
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
    public UserDetails loadUserByUsername(String username) {
        User user = userRepository.getUserByUsername(username);
        if (user == null) {
            throw new org.springframework.security.core.userdetails.UsernameNotFoundException(
                    String.format("User for '%s' not exists ", username));
        }
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.getAuthorities()
        );
    }
}
