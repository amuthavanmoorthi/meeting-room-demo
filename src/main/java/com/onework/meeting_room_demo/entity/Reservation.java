package com.onework.meeting_room_demo.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "start_time", nullable = false)
    private OffsetDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private OffsetDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.processing;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "participant_groups", length = 255)
    private String participantGroups;

    @Column(name = "meeting_purpose", length = 255)
    private String meetingPurpose;

    @Column(name = "attendee_count")
    private Integer attendeeCount;


    public Long getId() { return id; }
    public Room getRoom() { return room; }
    public User getUser() { return user; }
    public OffsetDateTime getStartTime() { return startTime; }
    public OffsetDateTime getEndTime() { return endTime; }
    public Status getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public String getParticipantGroups() { return participantGroups; }
    public String getMeetingPurpose() { return meetingPurpose; }
    public Integer getAttendeeCount() { return attendeeCount; }

    public void setRoom(Room room) { this.room = room; }
    public void setUser(User user) { this.user = user; }
    public void setStartTime(OffsetDateTime startTime) { this.startTime = startTime; }
    public void setEndTime(OffsetDateTime endTime) { this.endTime = endTime; }
    public void setStatus(Status status) { this.status = status; }
    public void setParticipantGroups(String participantGroups) { this.participantGroups = participantGroups; }
    public void setMeetingPurpose(String meetingPurpose) { this.meetingPurpose = meetingPurpose; }
    public void setAttendeeCount(Integer attendeeCount) { this.attendeeCount = attendeeCount; }

}
