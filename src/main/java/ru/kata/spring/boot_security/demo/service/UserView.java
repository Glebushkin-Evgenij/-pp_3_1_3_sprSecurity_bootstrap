package ru.kata.spring.boot_security.demo.service;

public class UserView {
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