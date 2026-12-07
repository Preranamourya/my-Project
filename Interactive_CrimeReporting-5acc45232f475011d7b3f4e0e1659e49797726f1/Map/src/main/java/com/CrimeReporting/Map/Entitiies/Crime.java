package com.CrimeReporting.Map.Entitiies;

import com.CrimeReporting.Map.Enums.ReportStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.UUID;

@Entity
@Table(name = "crime", indexes = {
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_created_at", columnList = "createdAt"),
        @Index(name = "idx_status", columnList = "reportStatus"),
        @Index(name = "idx_location", columnList = "latitude, longitude")
})
@Getter
@Setter
public class Crime {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID crimeId;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false, length = 500)
    private String description;

    private double latitude;

    private double longitude;

    private Timestamp reportedAt ;

    @Enumerated(EnumType.STRING)
    private ReportStatus reportStatus;

    @ManyToOne
    @JoinColumn(name = "userId")
    private User user;

    private int trustScore = 50;

    private Timestamp createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = new Timestamp(System.currentTimeMillis());
    }


}
