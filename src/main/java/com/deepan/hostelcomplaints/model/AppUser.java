package com.deepan.hostelcomplaints.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * A person who can log in. @Entity means JPA/Hibernate maps this class
 * to the "app_users" table (we avoid the name "user" because it is a reserved word in SQL).
 */
@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // database generates 1, 2, 3 ...
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true) // email is the login name, so no duplicates
    private String email;

    @Column(nullable = false)
    private String password; // stored as a BCrypt hash, never as plain text

    @Enumerated(EnumType.STRING) // store "STUDENT"/"WARDEN" instead of 0/1
    @Column(nullable = false)
    private Role role;

    private String roomNumber; // only students have a room

    protected AppUser() {
        // JPA needs an empty constructor
    }

    public AppUser(String name, String email, String password, Role role, String roomNumber) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.roomNumber = roomNumber;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public String getRoomNumber() { return roomNumber; }
}
