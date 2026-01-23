package com.onework.meeting_room_demo.dto;

import com.onework.meeting_room_demo.entity.User;

public class UserSummaryDto {
    private Long id;
    private String username;
    private String jobNumber;
    private String phone;
    private String role;

    public UserSummaryDto() {}

    public UserSummaryDto(Long id, String username, String jobNumber, String phone, String role) {
        this.id = id;
        this.username = username;
        this.jobNumber = jobNumber;
        this.phone = phone;
        this.role = role;
    }

    public static UserSummaryDto from(User u) {
        if (u == null) return null;
        return new UserSummaryDto(
                u.getId(),
                u.getUsername(),
                u.getJobNumber(),
                u.getPhone(),
                u.getRole() == null ? null : String.valueOf(u.getRole())
        );
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getJobNumber() { return jobNumber; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }

    public void setId(Long id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setJobNumber(String jobNumber) { this.jobNumber = jobNumber; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setRole(String role) { this.role = role; }
}
