package ru.kata.spring.boot_security.demo.service;

import org.springframework.stereotype.Service;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import java.util.Optional;
import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {
    private final RoleRepository rolesRepository;
    public List <Role> getRoles() {
        return rolesRepository.findAll();
    }
    public RoleServiceImpl(RoleRepository rolesRepository) {
        this.rolesRepository = rolesRepository;
    }
    @Override
    public Role findRoleBy(String roleName) {
        // Получаем Optional
        Optional<Role> roleOptional = Optional.ofNullable(rolesRepository.findByRole(roleName));

        // Проверяем, есть ли значение
        if (roleOptional.isPresent()) {
            return roleOptional.get();
        } else {
            // Если нет — кидаем исключение вручную
            throw new IllegalArgumentException("Роль не найдена: " + roleName);
        }
    }

}
