package ro.uvt.wellsync.dto;

public class ImportRowErrorDto {

    private int row;
    private String reason;

    public ImportRowErrorDto() {}

    public ImportRowErrorDto(int row, String reason) {
        this.row = row;
        this.reason = reason;
    }

    // Getters
    public int getRow() { return row; }
    public String getReason() { return reason; }

    // Setters
    public void setRow(int row) { this.row = row; }
    public void setReason(String reason) { this.reason = reason; }
}
