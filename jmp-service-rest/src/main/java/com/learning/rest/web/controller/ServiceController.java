package com.learning.rest.web.controller;

import com.learning.rest.api.SubscriptionService;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.Subscription;
import com.learning.rest.dto.SubscriptionRequestDto;
import com.learning.rest.dto.SubscriptionResponseDto;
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
@RequestMapping("/api/v2/subscriptions")
@Tag(name = "Subscriptions (Level 2 REST)", description = "CRUD operations for Subscription resources using HTTP verbs & status codes")
public class ServiceController {

    private final SubscriptionService subscriptionService;
    private final ConversionService conversionService;

    public ServiceController(
            SubscriptionService subscriptionService,
            @Qualifier("mvcConversionService") ConversionService conversionService) {
        this.subscriptionService = subscriptionService;
        this.conversionService = conversionService;
    }

    @Operation(summary = "Create a new subscription", description = "Creates a subscription for an existing userId. Any id in request body is ignored.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Subscription created"),
            @ApiResponse(responseCode = "400", description = "Missing userId"),
            @ApiResponse(responseCode = "404", description = "Referenced user not found")
    })
    @PostMapping
    public ResponseEntity<SubscriptionResponseDto> createSubscription(@RequestBody SubscriptionRequestDto dto) {
        Subscription toCreate = conversionService.convert(dto, Subscription.class);
        toCreate.setId(null); // Req #8: id is only used for updating
        Subscription created = subscriptionService.createSubscription(toCreate);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(conversionService.convert(created, SubscriptionResponseDto.class));
    }

    @Operation(summary = "Update an existing subscription", description = "Reassigns a subscription identified by dto.id to a new userId.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Subscription updated"),
            @ApiResponse(responseCode = "400", description = "Missing subscription id or userId"),
            @ApiResponse(responseCode = "404", description = "Subscription or user not found")
    })
    @PutMapping
    public ResponseEntity<SubscriptionResponseDto> updateSubscription(@RequestBody SubscriptionRequestDto dto) {
        Subscription toUpdate = conversionService.convert(dto, Subscription.class);
        Subscription updated = subscriptionService.updateSubscription(toUpdate);
        return ResponseEntity.ok(conversionService.convert(updated, SubscriptionResponseDto.class));
    }

    @Operation(summary = "Delete a subscription by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Subscription deleted"),
            @ApiResponse(responseCode = "404", description = "Subscription not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubscription(
            @Parameter(description = "ID of the subscription to delete", example = "1") @PathVariable Long id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get a subscription by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Subscription found"),
            @ApiResponse(responseCode = "404", description = "Subscription not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponseDto> getSubscription(
            @Parameter(description = "ID of the subscription to fetch", example = "1") @PathVariable Long id) {
        Subscription sub = subscriptionService.getSubscription(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        return ResponseEntity.ok(conversionService.convert(sub, SubscriptionResponseDto.class));
    }

    @Operation(summary = "Get all subscriptions")
    @ApiResponse(responseCode = "200", description = "List of all subscriptions returned")
    @GetMapping
    public ResponseEntity<List<SubscriptionResponseDto>> getAllSubscription() {
        List<SubscriptionResponseDto> result = subscriptionService.getAllSubscriptions().stream()
                .map(sub -> conversionService.convert(sub, SubscriptionResponseDto.class))
                .toList();
        return ResponseEntity.ok(result);
    }
}