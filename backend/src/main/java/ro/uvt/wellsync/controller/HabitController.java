package ro.uvt.wellsync.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.uvt.wellsync.dto.CategoryResponseDto;
import ro.uvt.wellsync.dto.HabitDto;
import ro.uvt.wellsync.dto.HabitLogDto;
import ro.uvt.wellsync.dto.HabitLogResponseDto;
import ro.uvt.wellsync.dto.HabitResponseDto;
import ro.uvt.wellsync.service.HabitService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/habits")
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    // GET /api/v1/habits
    @GetMapping
    public List<HabitResponseDto> getHabits(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return habitService.getHabits(userId, date);
    }

    @GetMapping("/categories")
    public List<CategoryResponseDto> getCategories(@RequestParam(required = false) UUID userId) {
        return habitService.getCategories(userId);
    }

    // POST /api/v1/habits
    @PostMapping
    public ResponseEntity<HabitResponseDto> createHabit(
            @RequestParam(required = false) UUID userId,
            @RequestBody(required = false) HabitDto dto) {
        return new ResponseEntity<>(habitService.createHabit(userId, dto), HttpStatus.CREATED);
    }

    // PATCH /api/v1/habits/{id}
    @PatchMapping("/{id}")
    public HabitResponseDto updateHabit(
            @PathVariable Integer id,
            @RequestParam(required = false) UUID userId,
            @RequestBody(required = false) HabitDto dto) {
        return habitService.updateHabit(userId, id, dto);
    }

    // DELETE /api/v1/habits/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHabit(
            @PathVariable Integer id,
            @RequestParam(required = false) UUID userId) {
        habitService.deleteHabit(userId, id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/v1/habits/{id}/logs
    @PostMapping("/{id}/logs")
    public ResponseEntity<HabitLogResponseDto> checkHabit(
            @PathVariable Integer id,
            @RequestParam(required = false) UUID userId,
            @RequestBody(required = false) HabitLogDto dto) {
        return new ResponseEntity<>(habitService.checkHabit(userId, id, dto), HttpStatus.CREATED);
    }

    @PostMapping("/{id}/logs/today")
    public HabitResponseDto advanceToday(
            @PathVariable Integer id,
            @RequestParam(required = false) UUID userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "false") boolean complete) {
        return habitService.advanceToday(userId, id, date, complete);
    }

    // DELETE /api/v1/habits/{id}/logs/{date}
    @DeleteMapping("/{id}/logs/{date}")
    public ResponseEntity<Void> uncheckHabit(
            @PathVariable Integer id,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) UUID userId) {
        habitService.uncheckHabit(userId, id, date);
        return ResponseEntity.noContent().build();
    }
}
