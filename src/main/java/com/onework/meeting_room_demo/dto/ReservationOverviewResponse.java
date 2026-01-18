package com.onework.meeting_room_demo.dto;

import com.onework.meeting_room_demo.entity.Status;

import java.time.OffsetDateTime;

public class ReservationOverviewResponse {
    public Long appointmentNumber;          // reservations.id
    public OffsetDateTime startTime;         // date+time from here
    public OffsetDateTime endTime;

    public Long roomId;
    public String conferenceRoom;           // rooms.name
    public Integer capacity;                // rooms.capacity

    public Long userId;
    public String jobNumber;                // users.job_number
    public String reservationPerson;        // users.username
    public String contactNumber;            // users.phone

    public String participationGroups;      // reservations.participant_groups
    public String meetingPurpose;           // reservations.meeting_purpose
    public Integer numberOfUsers;           // reservations.attendee_count

    public Status status;

    public static ReservationOverviewResponse of(
            Long reservationId,
            OffsetDateTime startTime,
            OffsetDateTime endTime,
            Long roomId,
            String roomName,
            Integer capacity,
            Long userId,
            String jobNumber,
            String username,
            String phone,
            String groups,
            String purpose,
            Integer attendeeCount,
            Status status
    ) {
        ReservationOverviewResponse r = new ReservationOverviewResponse();
        r.appointmentNumber = reservationId;
        r.startTime = startTime;
        r.endTime = endTime;
        r.roomId = roomId;
        r.conferenceRoom = roomName;
        r.capacity = capacity;
        r.userId = userId;
        r.jobNumber = jobNumber;
        r.reservationPerson = username;
        r.contactNumber = phone;
        r.participationGroups = groups;
        r.meetingPurpose = purpose;
        r.numberOfUsers = attendeeCount;
        r.status = status;
        return r;
    }
}
