package com.onework.meeting_room_demo.controller;

import com.onework.meeting_room_demo.dto.ReservationCreateRequest;
import com.onework.meeting_room_demo.dto.ReservationOverviewResponse;
import com.onework.meeting_room_demo.dto.ReservationStatusUpdateRequest;
import com.onework.meeting_room_demo.entity.Reservation;
import com.onework.meeting_room_demo.entity.Status;
import com.onework.meeting_room_demo.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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

    // 1) Overview list (11 columns)
    @GetMapping("/reservations")
    public List<ReservationOverviewResponse> overview() {
        return reservationService.getOverview();
    }

    // 2) Create reservation (processing)
    @PostMapping("/reservations")
    public Reservation create(@RequestBody ReservationCreateRequest req) {
        return reservationService.createReservation(req);
    }

    // 3) Approve/Reject
    @PatchMapping("/reservations/{id}/status")
    public Reservation updateStatus(@PathVariable Long id, @RequestBody ReservationStatusUpdateRequest req) {
        Status s = Status.valueOf(req.status); // must be "approved" or "rejected" (or "processing" if you allow)
        return reservationService.updateStatus(id, s);
    }

    // 4) Daily schedule (approved only)
    // Example: /api/schedule/daily?date=2026-01-16
    @GetMapping("/schedule/daily")
    public List<Reservation> daily(@RequestParam String date) {
        LocalDate d = LocalDate.parse(date);
        return reservationService.getDailySchedule(d, ZoneId.of("Asia/Taipei"));
    }

    // 5) Monthly stats
    // Example: /api/stats/monthly?month=2026-01
    @GetMapping("/stats/monthly")
    public Map<Status, Long> monthly(@RequestParam String month) {
        YearMonth ym = YearMonth.parse(month);
        return reservationService.getMonthlyStats(ym, ZoneId.of("Asia/Taipei"));
    }

    // Simple error handling (keeps task clean)
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<?> handle(RuntimeException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
