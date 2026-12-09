package com.learning.rest.web.level1;

import com.learning.rest.api.UserService;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.User;
import com.learning.rest.dto.UserRequestDto;
import com.learning.rest.dto.UserResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.convert.ConversionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Level 1 — Users (Resources)", description = "Separate resource URIs, but still uses only POST and 200 OK")
public class Level1UserController {

    private final UserService userService;
    private final ConversionService conversionService;

    public Level1UserController(
            UserService userService,
            @Qualifier("mvcConversionService") ConversionService conversionService) {
        this.userService = userService;
        this.conversionService = conversionService;
    }

    @Operation(summary = "[Level 1] Create user via POST")
    @PostMapping("/create")
    public ResponseEntity<UserResponseDto> createUser(@RequestBody UserRequestDto dto) {
        User u = conversionService.convert(dto, User.class);
        u.setId(null);
        return ResponseEntity.ok(conversionService.convert(userService.createUser(u), UserResponseDto.class));
    }

    @Operation(summary = "[Level 1] Update user via POST")
    @PostMapping("/update")
    public ResponseEntity<UserResponseDto> updateUser(@RequestBody UserRequestDto dto) {
        User u = conversionService.convert(dto, User.class);
        return ResponseEntity.ok(conversionService.convert(userService.updateUser(u), UserResponseDto.class));
    }

    @Operation(summary = "[Level 1] Delete user via POST")
    @PostMapping("/{id}/delete")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(Map.of("result", "User " + id + " deleted"));
    }

    @Operation(summary = "[Level 1] Get single user via POST")
    @PostMapping("/{id}/get")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable Long id) {
        User u = userService.getUser(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return ResponseEntity.ok(conversionService.convert(u, UserResponseDto.class));
    }

    @Operation(summary = "[Level 1] Get all users via POST")
    @PostMapping("/all")
    public ResponseEntity<List<UserResponseDto>> getAllUser() {
        List<UserResponseDto> list = userService.getAllUsers().stream()
                .map(u -> conversionService.convert(u, UserResponseDto.class))
                .toList();
        return ResponseEntity.ok(list);
    }
}