package com.onework.meeting_room_demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public class ReservationCreateRequest {

    @NotNull(message = "roomId is required")
    @Positive(message = "roomId must be positive")
    public Long roomId;

    @NotNull(message = "userId is required")
    @Positive(message = "userId must be positive")
    public Long userId;

    @NotNull(message = "startTime is required")
    public OffsetDateTime startTime;

    @NotNull(message = "endTime is required")
    public OffsetDateTime endTime;

    @NotBlank(message = "participantGroups is required")
    @Size(max = 255, message = "participantGroups must be <= 255 characters")
    public String participantGroups;

    @NotBlank(message = "meetingPurpose is required")
    @Size(max = 255, message = "meetingPurpose must be <= 255 characters")
    public String meetingPurpose;

    @NotNull(message = "attendeeCount is required")
    @Min(value = 1, message = "attendeeCount must be at least 1")
    @Max(value = 1000, message = "attendeeCount is too large")
    public Integer attendeeCount;
}
