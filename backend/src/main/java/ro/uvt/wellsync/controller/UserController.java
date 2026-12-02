package ro.uvt.wellsync.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.uvt.wellsync.dto.UserDto;
import ro.uvt.wellsync.dto.UserResponseDto;
import ro.uvt.wellsync.service.UserService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // GET /api/v1/users
    @GetMapping
    public List<UserResponseDto> getAllUsers() {
        return userService.getAllUsers();
    }

    // GET /api/v1/users/{id}
    @GetMapping("/{id}")
    public UserResponseDto getUserById(@PathVariable UUID id) {
        return userService.getUserById(id);
    }

    // POST /api/v1/users
    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@RequestBody UserDto dto) {
        return new ResponseEntity<>(userService.createUser(dto), HttpStatus.CREATED);
    }

    // PATCH /api/v1/users/{id}
    @PatchMapping("/{id}")
    public UserResponseDto updateUser(@PathVariable UUID id, @RequestBody UserDto dto) {
        return userService.updateUser(id, dto);
    }

    // DELETE /api/v1/users/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/v1/users/{id}/history
    @DeleteMapping("/{id}/history")
    public ResponseEntity<Void> deleteHistory(@PathVariable UUID id) {
        userService.deleteHistory(id);
        return ResponseEntity.noContent().build();
    }
}