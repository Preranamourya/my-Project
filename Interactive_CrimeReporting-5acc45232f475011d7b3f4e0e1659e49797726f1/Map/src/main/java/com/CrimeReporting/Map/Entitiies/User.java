package com.CrimeReporting.Map.Entitiies;

import com.CrimeReporting.Map.Enums.Roles;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_email", columnList = "email")
})
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID userId;

    @Column(unique = true , nullable = false)
    private String email;

    private String passwordHash;

    private int creditibilityScore = 50;

    @Enumerated(EnumType.STRING)
    private Roles role;

    @OneToMany(mappedBy = "user" , fetch = FetchType.LAZY)
    private List<Crime> crimes ;

    private Timestamp createdAt;

    private Timestamp updatedAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = new Timestamp(System.currentTimeMillis());
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = new Timestamp(System.currentTimeMillis());
    }
}
