
package ru.kata.spring.boot_security.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kata.spring.boot_security.demo.model.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    // Spring Data автоматически поймет: "найди по полю role в классе Role"
    Role findByRole(String role);
}