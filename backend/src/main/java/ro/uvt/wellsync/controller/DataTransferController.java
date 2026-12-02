package ro.uvt.wellsync.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ro.uvt.wellsync.dto.ImportReportDto;
import ro.uvt.wellsync.service.DataTransferService;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class DataTransferController {

    private static final MediaType CSV_UTF8 = MediaType.parseMediaType("text/csv; charset=UTF-8");

    private final DataTransferService dataTransferService;

    public DataTransferController(DataTransferService dataTransferService) {
        this.dataTransferService = dataTransferService;
    }

    // GET /api/v1/export
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportHistory(@RequestParam(required = false) UUID userId) {
        byte[] csv = dataTransferService.exportCsv(userId);
        return ResponseEntity.ok()
                .contentType(CSV_UTF8)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"wellsync-history.csv\"")
                .body(csv);
    }

    // POST /api/v1/import
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportReportDto importHistory(
            @RequestParam(required = false) UUID userId,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        return dataTransferService.importCsv(userId, file);
    }
}
