package com.learning.rest.web.controller;

import com.learning.rest.api.UserService;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.User;
import com.learning.rest.dto.UserRequestDto;
import com.learning.rest.dto.UserResponseDto;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@RequestBody UserRequestDto dto) {
        User toCreate = toDomain(dto, false); // Req #5: ignore id on create
        User created = userService.createUser(toCreate);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(created));
    }

    @PutMapping
    public ResponseEntity<UserResponseDto> updateUser(@RequestBody UserRequestDto dto) {
        User toUpdate = toDomain(dto, true); // Req #5: require id on update
        User updated = userService.updateUser(toUpdate);
        return ResponseEntity.ok(toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable Long id) {
        User user = userService.getUser(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return ResponseEntity.ok(toDto(user));
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUser() {
        List<UserResponseDto> users = userService.getAllUsers().stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(users);
    }

    // Temporary mapping helpers — replaced by Spring Converters in Step 6
    private User toDomain(UserRequestDto dto, boolean includeId) {
        LocalDate birthday = Optional.ofNullable(dto.getBirthday())
                .filter(s -> !s.isBlank())
                .map(LocalDate::parse)
                .orElse(null);
        return new User(includeId ? dto.getId() : null, dto.getName(), dto.getSurname(), birthday);
    }

    private UserResponseDto toDto(User user) {
        String birthday = Optional.ofNullable(user.getBirthday()).map(LocalDate::toString).orElse(null);
        return new UserResponseDto(user.getId(), user.getName(), user.getSurname(), birthday);
    }
}