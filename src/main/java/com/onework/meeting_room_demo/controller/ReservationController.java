package com.onework.meeting_room_demo.controller;

import com.onework.meeting_room_demo.dto.CancelRequest;
import com.onework.meeting_room_demo.dto.ReservationCreateRequest;
import com.onework.meeting_room_demo.dto.ReservationOverviewResponse;
import com.onework.meeting_room_demo.dto.ReservationStatusUpdateRequest;
import com.onework.meeting_room_demo.entity.Reservation;
import com.onework.meeting_room_demo.entity.Status;
import com.onework.meeting_room_demo.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/reservations")
    public List<ReservationOverviewResponse> overview(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) String roomName
    ) {
        ZoneId zoneId = ZoneId.of("Asia/Taipei");

        OffsetDateTime startTs = parseDateOrDateTimeStart(start, zoneId);
        OffsetDateTime endTs = parseDateOrDateTimeEndExclusive(end, zoneId);
        Status s = (status == null || status.isBlank()) ? null : Status.valueOf(status.trim());
        String rn = (roomName == null || roomName.isBlank()) ? null : roomName.trim();

        if (startTs == null && endTs == null && s == null && roomId == null && rn == null) {
            return reservationService.getOverview();
        }
        return reservationService.getOverviewFiltered(startTs, endTs, s, roomId, rn);
    }

    @GetMapping("/rooms/{roomId}/reservations")
    public List<ReservationOverviewResponse> byRoomId(@PathVariable Long roomId) {
        return reservationService.getOverviewByRoomId(roomId);
    }

    // ✅ Create (validation enabled)
    @PostMapping("/reservations")
    public Reservation create(@Valid @RequestBody ReservationCreateRequest req) {
        return reservationService.createReservation(req);
    }

    @PatchMapping("/reservations/{id}/status")
    public Reservation updateStatus(@PathVariable Long id, @RequestBody ReservationStatusUpdateRequest req) {
        if (req == null || req.status == null || req.status.isBlank()) {
            throw new IllegalArgumentException("status is required");
        }
        Status s = Status.valueOf(req.status.trim());
        return reservationService.updateStatus(id, s);
    }

    @GetMapping("/schedule/daily")
    public List<Reservation> daily(@RequestParam String date) {
        LocalDate d = LocalDate.parse(date);
        return reservationService.getDailySchedule(d, ZoneId.of("Asia/Taipei"));
    }

    @GetMapping("/stats/monthly")
    public Map<Status, Long> monthly(@RequestParam String month) {
        YearMonth ym = YearMonth.parse(month);
        return reservationService.getMonthlyStats(ym, ZoneId.of("Asia/Taipei"));
    }

    @PostMapping("/reservations/{id}/cancel")
    public Reservation cancel(@PathVariable Long id, @RequestBody CancelRequest req) {
        return reservationService.cancel(id, req.getReason(), req.getRemarks());
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<?> handle(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    private OffsetDateTime parseDateOrDateTimeStart(String value, ZoneId zoneId) {
        if (value == null || value.isBlank()) return null;
        String v = value.trim();

        if (v.length() == 10) {
            LocalDate d = LocalDate.parse(v);
            return d.atStartOfDay(zoneId).toOffsetDateTime();
        }
        return OffsetDateTime.parse(v);
    }

    private OffsetDateTime parseDateOrDateTimeEndExclusive(String value, ZoneId zoneId) {
        if (value == null || value.isBlank()) return null;
        String v = value.trim();

        if (v.length() == 10) {
            LocalDate d = LocalDate.parse(v);
            return d.plusDays(1).atStartOfDay(zoneId).toOffsetDateTime();
        }
        return OffsetDateTime.parse(v);
    }
}
