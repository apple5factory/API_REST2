package com.demo.devoir1.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Entity
@Table(name="users")
public class User {
    @Id
    private String id;
    private String title;
    private String firstName;
    private String lastName;
    @Column(updatable=false)
    private String email;
    private String organization;
    private LocalDate dateOfBirth;
    private Instant registerDate;
    private String phone;
    private String picture;
    @Embedded
    private Location location;

    @PrePersist
    public void initialiser() {
        id = UUID.randomUUID().toString();
        registerDate = Instant.now();
    }
}
