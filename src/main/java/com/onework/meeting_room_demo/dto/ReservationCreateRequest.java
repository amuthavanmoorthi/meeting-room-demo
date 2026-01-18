package com.onework.meeting_room_demo.dto;

import java.time.OffsetDateTime;

public class ReservationCreateRequest {
    public Long roomId;
    public Long userId;
    public OffsetDateTime startTime;
    public OffsetDateTime endTime;

    // screenshot fields
    public String participantGroups;
    public String meetingPurpose;
    public Integer attendeeCount;
}
