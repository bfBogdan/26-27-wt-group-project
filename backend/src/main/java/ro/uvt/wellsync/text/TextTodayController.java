package ro.uvt.wellsync.text;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.HtmlUtils;
import ro.uvt.wellsync.dto.HabitResponseDto;
import ro.uvt.wellsync.service.HabitService;

import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
public class TextTodayController {
    // Matches the demo user in the React frontend.
    private static final UUID DEMO_USER_ID = UUID.fromString("00000000-0000-4000-8000-000000000003");
    private final HabitService habitService;
    private final TextProgressService progress;

    public TextTodayController(HabitService habitService, TextProgressService progress) {
        this.habitService = habitService;
        this.progress = progress;
    }

    @GetMapping(value = "/text/today", produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> today() {
        LocalDate date = LocalDate.now();
        var habits = habitService.getHabits(DEMO_USER_ID, date);
        long complete = habits.stream().filter(HabitResponseDto::isCompleted).count();
        String activity = habits.isEmpty()
                ? "<p>No habits yet.</p>"
                : habits.stream()
                        .map(this::habitRow)
                        .collect(Collectors.joining("\n", "<ul>\n", "\n</ul>"));

        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body("""
                <!doctype html>
                <html lang="en">
                <head><meta charset="utf-8"><title>Today | WellSync</title></head>
                <body>
                <main>
                  <h1>WellSync Today</h1>
                  <p>Date: %s</p>
                  <p>%d of %d habits complete.</p>
                  <p>Use Up and Down to select an action, then Enter to submit it.</p>
                  %s
                </main>
                </body>
                </html>
                """.formatted(date, complete, habits.size(), activity));
    }

    @PostMapping(value = "/text/today/{id}/progress", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<Void> changeProgress(
            @PathVariable int id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam String change) {
        switch (change) {
            case "Increase by 1" -> habitService.advanceToday(DEMO_USER_ID, id, date, false);
            case "Decrease by 1" -> progress.decreaseToday(DEMO_USER_ID, id, date);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid progress action.");
        }
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .location(URI.create("/text/today#habit-" + id)).build();
    }

    private String habitRow(HabitResponseDto habit) {
        return """
                <li id="habit-%d">%s: %d / %d (%s)
                  <form action="/text/today/%d/progress" method="post">
                    <input type="hidden" name="date" value="%s">
                    <input type="submit" name="change" value="Decrease by 1"%s>
                    <input type="submit" name="change" value="Increase by 1"%s>
                  </form>
                </li>
                """.formatted(habit.getId(), HtmlUtils.htmlEscape(habit.getName()),
                habit.getCompletedAmount(), habit.getDailyTarget(),
                habit.isCompleted() ? "complete" : "incomplete",
                habit.getId(), habit.getDate(),
                habit.getCompletedAmount() == 0 ? " disabled" : "",
                habit.isCompleted() ? " disabled" : "");
    }
}
