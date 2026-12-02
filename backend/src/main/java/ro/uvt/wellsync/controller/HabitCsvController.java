package ro.uvt.wellsync.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import ro.uvt.wellsync.service.HabitCsvService;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class HabitCsvController {
    private final HabitCsvService csvService;

    public HabitCsvController(HabitCsvService csvService) {
        this.csvService = csvService;
    }

    @GetMapping(value = "/export", produces = "text/csv")
    public ResponseEntity<String> exportHistory(@RequestParam(required = false) UUID userId) {
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"wellsync-history.csv\"")
                .body(csvService.exportHistory(userId));
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public HabitCsvService.ImportReport importHistory(
            @RequestParam(required = false) UUID userId,
            @RequestParam("file") MultipartFile file) {
        try {
            String csv = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(file.getBytes())).toString();
            return csvService.importHistory(userId, csv);
        } catch (CharacterCodingException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The CSV file must use UTF-8 encoding.", ex);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read the CSV file.", ex);
        }
    }
}
