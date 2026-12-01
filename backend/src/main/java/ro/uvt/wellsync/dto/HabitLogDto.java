package ro.uvt.wellsync.dto;

import java.time.LocalDate;

public class HabitLogDto {

    // Optional, default is today
    private LocalDate date;

    // Optional, default is the daily target
    private Integer amount;

    public HabitLogDto() {}

    public HabitLogDto(LocalDate date, Integer amount) {
        this.date = date;
        this.amount = amount;
    }

    // Getters
    public LocalDate getDate() { return date; }
    public Integer getAmount() { return amount; }

    // Setters
    public void setDate(LocalDate date) { this.date = date; }
    public void setAmount(Integer amount) { this.amount = amount; }
}
