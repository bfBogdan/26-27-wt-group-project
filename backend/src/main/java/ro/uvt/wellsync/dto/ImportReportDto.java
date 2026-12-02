package ro.uvt.wellsync.dto;

import java.util.List;

public class ImportReportDto {

    private int totalRows;
    private int importedCount;
    private int failedCount;
    private List<ImportRowErrorDto> errors;

    public ImportReportDto() {}

    public ImportReportDto(int totalRows, int importedCount, int failedCount, List<ImportRowErrorDto> errors) {
        this.totalRows = totalRows;
        this.importedCount = importedCount;
        this.failedCount = failedCount;
        this.errors = errors;
    }

    // Getters
    public int getTotalRows() { return totalRows; }
    public int getImportedCount() { return importedCount; }
    public int getFailedCount() { return failedCount; }
    public List<ImportRowErrorDto> getErrors() { return errors; }

    // Setters
    public void setTotalRows(int totalRows) { this.totalRows = totalRows; }
    public void setImportedCount(int importedCount) { this.importedCount = importedCount; }
    public void setFailedCount(int failedCount) { this.failedCount = failedCount; }
    public void setErrors(List<ImportRowErrorDto> errors) { this.errors = errors; }
}
