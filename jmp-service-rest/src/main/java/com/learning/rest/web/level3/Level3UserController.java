package com.learning.rest.web.level3;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.learning.rest.api.UserService;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.User;
import com.learning.rest.dto.UserRequestDto;
import com.learning.rest.dto.UserResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.convert.ConversionService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v3/users")
@Tag(name = "Level 3 — Users (HATEOAS)", description = "Full REST with HTTP verbs, status codes, Location header & hypermedia _links")
public class Level3UserController {

    private final UserService userService;
    private final ConversionService conversionService;

    public Level3UserController(
            UserService userService,
            @Qualifier("mvcConversionService") ConversionService conversionService) {
        this.userService = userService;
        this.conversionService = conversionService;
    }

    @Operation(summary = "[Level 3] Create user and return HATEOAS links + Location header")
    @PostMapping
    public ResponseEntity<EntityModel<UserResponseDto>> createUser(@RequestBody UserRequestDto dto) {
        User toCreate = conversionService.convert(dto, User.class);
        toCreate.setId(null);
        User created = userService.createUser(toCreate);
        EntityModel<UserResponseDto> model = toModel(created);
        return ResponseEntity
                .created(model.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(model);
    }

    @Operation(summary = "[Level 3] Update user and return HATEOAS links")
    @PutMapping
    public ResponseEntity<EntityModel<UserResponseDto>> updateUser(@RequestBody UserRequestDto dto) {
        User toUpdate = conversionService.convert(dto, User.class);
        User updated = userService.updateUser(toUpdate);
        return ResponseEntity.ok(toModel(updated));
    }

    @Operation(summary = "[Level 3] Delete user by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "[Level 3] Get user by ID with HATEOAS links")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponseDto>> getUser(@PathVariable Long id) {
        User user = userService.getUser(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return ResponseEntity.ok(toModel(user));
    }

    @Operation(summary = "[Level 3] Get all users with item & collection HATEOAS links")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<UserResponseDto>>> getAllUser() {
        List<EntityModel<UserResponseDto>> items = userService.getAllUsers().stream()
                .map(this::toModel)
                .toList();
        CollectionModel<EntityModel<UserResponseDto>> collection = CollectionModel.of(
                items,
                linkTo(methodOn(Level3UserController.class).getAllUser()).withSelfRel()
        );
        return ResponseEntity.ok(collection);
    }

    private EntityModel<UserResponseDto> toModel(User user) {
        UserResponseDto dto = conversionService.convert(user, UserResponseDto.class);
        return EntityModel.of(
                dto,
                linkTo(methodOn(Level3UserController.class).getUser(dto.getId())).withSelfRel(),
                linkTo(methodOn(Level3UserController.class).getAllUser()).withRel("allUsers"),
                linkTo(methodOn(Level3UserController.class).updateUser(null)).withRel("update"),
                linkTo(methodOn(Level3UserController.class).deleteUser(dto.getId())).withRel("delete"),
                linkTo(methodOn(Level3ServiceController.class).createSubscription(null)).withRel("subscribe")
        );
    }
}