package com.kaabuydev.kaabuy.Models;

import jakarta.persistence.*;

@Entity
@Table(name = "staff")
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer staffId;

    @Column(unique = true, nullable = false, length = 100)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;  // Will be hashed with BCrypt

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(length = 200)
    private String storeName;

    @Column(nullable = false, length = 50)
    private String role;  // e.g., "ADMIN", "CASHIER", "MANAGER"

    // No-args constructor (required by JPA)
    public Staff() {}

    // All-args constructor
    public Staff(Integer staffId, String username, String password,
                 String firstName, String lastName, String storeName, String role) {
        this.staffId = staffId;
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.storeName = storeName;
        this.role = role;
    }

    // Getters & Setters
    public Integer getStaffId() { return staffId; }
    public void setStaffId(Integer staffId) { this.staffId = staffId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
