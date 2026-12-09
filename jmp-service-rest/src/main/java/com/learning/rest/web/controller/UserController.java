package com.learning.rest.web.controller;

import com.learning.rest.api.UserService;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.User;
import com.learning.rest.dto.UserRequestDto;
import com.learning.rest.dto.UserResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.convert.ConversionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/users")
@Tag(name = "Users (Level 2 REST)", description = "CRUD operations for User resources using HTTP verbs & status codes")
public class UserController {

    private final UserService userService;
    private final ConversionService conversionService;

    public UserController(
            UserService userService,
            @Qualifier("mvcConversionService") ConversionService conversionService) {
        this.userService = userService;
        this.conversionService = conversionService;
    }

    @Operation(summary = "Create a new user", description = "Creates a user. Any id provided in the request body is ignored.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input payload or birthday format (use YYYY-MM-DD)")
    })
    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@RequestBody UserRequestDto dto) {
        User toCreate = conversionService.convert(dto, User.class);
        toCreate.setId(null); // Req #5: id is only used for updating
        User created = userService.createUser(toCreate);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(conversionService.convert(created, UserResponseDto.class));
    }

    @Operation(summary = "Update an existing user", description = "Updates a user identified by the id field in UserRequestDto.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "400", description = "Missing user id or invalid payload"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PutMapping
    public ResponseEntity<UserResponseDto> updateUser(@RequestBody UserRequestDto dto) {
        User toUpdate = conversionService.convert(dto, User.class);
        User updated = userService.updateUser(toUpdate);
        return ResponseEntity.ok(conversionService.convert(updated, UserResponseDto.class));
    }

    @Operation(summary = "Delete a user by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID of the user to delete", example = "1") @PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get a user by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(
            @Parameter(description = "ID of the user to fetch", example = "1") @PathVariable Long id) {
        User user = userService.getUser(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return ResponseEntity.ok(conversionService.convert(user, UserResponseDto.class));
    }

    @Operation(summary = "Get all users")
    @ApiResponse(responseCode = "200", description = "List of all users returned")
    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUser() {
        List<UserResponseDto> result = userService.getAllUsers().stream()
                .map(user -> conversionService.convert(user, UserResponseDto.class))
                .toList();
        return ResponseEntity.ok(result);
    }
}