package ru.kata.spring.boot_security.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.service.RoleService;
import ru.kata.spring.boot_security.demo.service.UserService;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    public AdminController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping()
    public String getAllUsers(Model model) {
        List<User> users = userService.findAll();

        List<UserView> usersView = users.stream().map(u -> {
            Byte ageByte = (u.getAge() != null) ? u.getAge().byteValue() : null;
            Set<Role> roles = (u.getRoles() != null) ? u.getRoles() : Set.of();
            String rolesString = roles.stream()
                    .map(Role::getRole)
                    .collect(Collectors.joining(", "));

            return new UserView(u.getId(), u.getUsername(), u.getFirstName(),
                    u.getLastName(), ageByte, u.getEmail(), rolesString);
        }).toList();

        model.addAttribute("users", usersView);
        return "admin";
    }

    @GetMapping("/new")
    public String getAddNewUser(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("allroles", roleService.getRoles());
        return "admin/user-create";
    }

    @PostMapping()
    public String createUser(@ModelAttribute("user") User user,
                             @RequestParam("rolesList") String[] selectedRoles) {
        userService.saveUser(user, selectedRoles);
        return "redirect:/admin";
    }

    @GetMapping(value = "/{id}/edit")
    public String getEditForm(Model model, @PathVariable("id") Long id) {
        User user = userService.findById(id);
        model.addAttribute("user", user);
        model.addAttribute("userRoles", roleService.getRoles());
        return "admin/user-edit";
    }

    @PostMapping(value = "/update/{id}")
    public String updateUser(@PathVariable("id") Long id,
                             @RequestParam("firstName") String firstName,
                             @RequestParam("lastName") String lastName,
                             @RequestParam("age") Byte age,
                             @RequestParam("email") String email,
                             @RequestParam(value = "password", required = false) String password,
                             @RequestParam("rolesList") String[] selectedRoles) {

        User existingUser = userService.findById(id);

        // Обновляем данные
        existingUser.setFirstName(firstName);
        existingUser.setLastName(lastName);
        existingUser.setAge(age);
        existingUser.setEmail(email);

        // Обновляем пароль только если он введен (не пустой)
        if (password != null && !password.isEmpty()) {
            existingUser.setPassword(password); // В реальном проекте здесь нужен BCrypt
        }

        // Обновляем роли
        Set<Role> newRoles = new HashSet<>();
        if (selectedRoles != null) {
            for (String roleName : selectedRoles) {
                Role role = roleService.findByRole(roleName); // Метод должен искать по полю role (например, "ADMIN")
                if (role != null) {
                    newRoles.add(role);
                }
            }
        }
        existingUser.setRoles(newRoles);

        userService.saveUser(existingUser, null); // Передаем null для selectedRoles, так как роли уже установлены в объекте

        return "redirect:/admin";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id) {
        userService.deleteById(id);
        return "redirect:/admin";
    }

    private static class UserView {
        private final Long id;
        private final String username;
        private final String firstName;
        private final String lastName;
        private final Byte age;
        private final String email;
        private final String roles;

        public UserView(Long id, String username, String firstName, String lastName, Byte age, String email, String roles) {
            this.id = id;
            this.username = username;
            this.firstName = firstName;
            this.lastName = lastName;
            this.age = age;
            this.email = email;
            this.roles = roles;
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public Byte getAge() { return age; }
        public String getEmail() { return email; }
        public String getRoles() { return roles; }
    }
}
