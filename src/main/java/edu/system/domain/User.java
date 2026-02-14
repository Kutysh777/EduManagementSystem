package edu.system.domain;

import java.util.Objects;


public abstract class User {


    private Long id;
    private String fullName;
    private String email;
    private String password;
    private String role;


    public User(Long id, String fullName, String email, String password, String role) {
        setFullName(fullName);
        setEmail(email);
        setPassword(password);
        this.id = id;
        this.role = role;
    }


    public abstract String getDashboardInfo();


    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getRole() { return role; }


    public void setId(Long id) { this.id = id; }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty");
        }
        this.fullName = fullName.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        this.email = email.trim().toLowerCase();
    }

    public void setPassword(String password) {
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters");
        }
        this.password = password;
    }

    public void setRole(String role) { this.role = role; }


    @Override
    public String toString() {
        return "User{id=" + id +
                ", fullName='" + fullName + "'" +
                ", email='" + email + "'" +
                ", role='" + role + "'}";
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(email, user.email);
    }


    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}