package com.onework.meeting_room_demo.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60, unique = true)
    private String username;

    @Column(nullable = false, length = 120, unique = true)
    private String email;

    @Column(nullable = false, length = 20)
    private String role;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "job_number", length = 60)
    private String jobNumber;

    @Column(name = "phone", length = 30)
    private String phone;

    // ---------- Getters ----------
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public String getJobNumber() { return jobNumber; }
    public String getPhone() { return phone; }

    // ---------- Setters ----------
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(String role) { this.role = role; }
    public void setJobNumber(String jobNumber) { this.jobNumber = jobNumber; }
    public void setPhone(String phone) { this.phone = phone; }
}
