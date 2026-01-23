package com.onework.meeting_room_demo.service;

import com.onework.meeting_room_demo.dto.ReservationCreateRequest;
import com.onework.meeting_room_demo.dto.ReservationOverviewResponse;
import com.onework.meeting_room_demo.entity.*;
import com.onework.meeting_room_demo.repository.ReservationRepository;
import com.onework.meeting_room_demo.repository.RoomRepository;
import com.onework.meeting_room_demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              RoomRepository roomRepository,
                              UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Reservation createReservation(ReservationCreateRequest req) {
        if (req == null) throw new IllegalArgumentException("Request body is required");

        Room room = roomRepository.findById(req.roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + req.roomId));
        User user = userRepository.findById(req.userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + req.userId));

        if (req.startTime == null || req.endTime == null) {
            throw new IllegalArgumentException("startTime and endTime are required");
        }
        if (!req.endTime.isAfter(req.startTime)) {
            throw new IllegalArgumentException("endTime must be after startTime");
        }

        if (req.attendeeCount == null) throw new IllegalArgumentException("attendeeCount is required");
        if (req.attendeeCount < 1) throw new IllegalArgumentException("attendeeCount must be at least 1");

        Integer cap = room.getCapacity();
        if (cap != null && req.attendeeCount > cap) {
            throw new IllegalArgumentException("attendeeCount cannot exceed room capacity (" + cap + ")");
        }

        String participantGroups = sanitizeRequired(req.participantGroups, 255, "participantGroups");
        String meetingPurpose = sanitizeRequired(req.meetingPurpose, 255, "meetingPurpose");

        boolean overlap = reservationRepository.existsActiveOverlap(room.getId(), req.startTime, req.endTime);
        if (overlap) {
            throw new IllegalStateException("Cannot create: time slot overlaps an existing reservation");
        }

        Reservation r = new Reservation();
        r.setRoom(room);
        r.setUser(user);
        r.setStartTime(req.startTime);
        r.setEndTime(req.endTime);
        r.setStatus(Status.processing);
        r.setParticipantGroups(participantGroups);
        r.setMeetingPurpose(meetingPurpose);
        r.setAttendeeCount(req.attendeeCount);

        return reservationRepository.save(r);
    }

    @Transactional
    public Reservation updateStatus(Long reservationId, Status newStatus) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));

        Status current = r.getStatus();
        if (!isValidTransition(current, newStatus)) {
            throw new IllegalStateException("Invalid status transition: " + current + " -> " + newStatus);
        }

        if (newStatus == Status.approved) {
            boolean overlap = reservationRepository.existsApprovedOverlapExcludingSelf(
                    r.getRoom().getId(), r.getId(), r.getStartTime(), r.getEndTime()
            );
            if (overlap) {
                throw new IllegalStateException("Cannot approve: time slot overlaps an approved reservation");
            }
        }

        r.setStatus(newStatus);
        if (newStatus == Status.cancelled && r.getCancelledAt() == null) {
            r.setCancelledAt(OffsetDateTime.now());
        }

        return reservationRepository.save(r);
    }

    private boolean isValidTransition(Status from, Status to) {
        if (from == null || to == null) return false;
        if (from == to) return true;

        return switch (from) {
            case processing -> (to == Status.approved || to == Status.rejected || to == Status.cancelled);
            case approved -> (to == Status.cancelled);
            case rejected -> false;
            case cancelled -> false;
        };
    }

    @Transactional(readOnly = true)
    public List<ReservationOverviewResponse> getOverview() {
        return mapToOverview(reservationRepository.findAllWithJoin());
    }

    @Transactional(readOnly = true)
    public List<ReservationOverviewResponse> getOverviewFiltered(OffsetDateTime start,
                                                                 OffsetDateTime end,
                                                                 Status status,
                                                                 Long roomId,
                                                                 String roomName) {
        return mapToOverview(reservationRepository.findAllFilteredWithJoin(start, end, status, roomId, roomName));
    }

    @Transactional(readOnly = true)
    public List<ReservationOverviewResponse> getOverviewByRoomId(Long roomId) {
        return mapToOverview(reservationRepository.findAllByRoomIdWithJoin(roomId));
    }

    @Transactional(readOnly = true)
    public List<ReservationOverviewResponse> getOverviewByRoomName(String roomName) {
        return mapToOverview(reservationRepository.findAllByRoomNameWithJoin(roomName));
    }

    private List<ReservationOverviewResponse> mapToOverview(List<Reservation> reservations) {
        return reservations.stream()
                .map(r -> ReservationOverviewResponse.of(
                        r.getId(),
                        r.getStartTime(),
                        r.getEndTime(),
                        r.getRoom().getId(),
                        r.getRoom().getName(),
                        r.getRoom().getCapacity(),
                        r.getUser().getId(),
                        r.getUser().getJobNumber(),
                        r.getUser().getUsername(),
                        r.getUser().getPhone(),
                        r.getParticipantGroups(),
                        r.getMeetingPurpose(),
                        r.getAttendeeCount(),
                        r.getStatus()
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Reservation> getDailySchedule(LocalDate date, ZoneId zoneId) {
        OffsetDateTime start = date.atStartOfDay(zoneId).toOffsetDateTime();
        OffsetDateTime end = date.plusDays(1).atStartOfDay(zoneId).toOffsetDateTime();
        return reservationRepository.findApprovedByDay(start, end);
    }

    @Transactional(readOnly = true)
    public Map<Status, Long> getMonthlyStats(YearMonth ym, ZoneId zoneId) {
        OffsetDateTime start = ym.atDay(1).atStartOfDay(zoneId).toOffsetDateTime();
        OffsetDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay(zoneId).toOffsetDateTime();

        Map<Status, Long> result = new EnumMap<>(Status.class);
        for (Object[] row : reservationRepository.countByStatusInRange(start, end)) {
            Status s = (Status) row[0];
            Long c = (Long) row[1];
            result.put(s, c);
        }
        for (Status s : Status.values()) result.putIfAbsent(s, 0L);
        return result;
    }

    @Transactional
    public Reservation cancel(Long id, String reason, String remarks) {
        Reservation r = reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + id));

        if (r.getStatus() == Status.cancelled) return r;
        if (r.getStatus() == Status.rejected) {
            throw new IllegalStateException("Rejected reservations cannot be cancelled");
        }

        String cleanReason = sanitizeRequired(reason, 255, "cancelReason");
        String cleanRemarks = sanitizeOptional(remarks, 500);

        r.setStatus(Status.cancelled);
        r.setCancelReason(cleanReason);
        r.setCancelRemarks(cleanRemarks);
        r.setCancelledAt(OffsetDateTime.now());
        return reservationRepository.save(r);
    }

    private String sanitizeRequired(String value, int maxLen, String fieldName) {
        if (value == null) throw new IllegalArgumentException(fieldName + " is required");
        String v = value.trim();
        if (v.isEmpty()) throw new IllegalArgumentException(fieldName + " is required");
        if (v.length() > maxLen) throw new IllegalArgumentException(fieldName + " must be <= " + maxLen + " characters");
        return v;
    }

    private String sanitizeOptional(String value, int maxLen) {
        if (value == null) return null;
        String v = value.trim();
        if (v.isEmpty()) return null;
        if (v.length() > maxLen) throw new IllegalArgumentException("remarks must be <= " + maxLen + " characters");
        return v;
    }
}
