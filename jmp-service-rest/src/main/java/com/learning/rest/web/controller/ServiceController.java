package com.learning.rest.web.controller;

import com.learning.rest.api.SubscriptionService;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.Subscription;
import com.learning.rest.domain.User;
import com.learning.rest.dto.SubscriptionRequestDto;
import com.learning.rest.dto.SubscriptionResponseDto;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/subscriptions")
public class ServiceController {

    private final SubscriptionService subscriptionService;

    public ServiceController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    public ResponseEntity<SubscriptionResponseDto> createSubscription(@RequestBody SubscriptionRequestDto dto) {
        Subscription created = subscriptionService.createSubscription(toDomain(dto, false));
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(created));
    }

    @PutMapping
    public ResponseEntity<SubscriptionResponseDto> updateSubscription(@RequestBody SubscriptionRequestDto dto) {
        Subscription updated = subscriptionService.updateSubscription(toDomain(dto, true));
        return ResponseEntity.ok(toDto(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponseDto> getSubscription(@PathVariable Long id) {
        Subscription sub = subscriptionService.getSubscription(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        return ResponseEntity.ok(toDto(sub));
    }

    @GetMapping
    public ResponseEntity<List<SubscriptionResponseDto>> getAllSubscription() {
        List<SubscriptionResponseDto> list = subscriptionService.getAllSubscriptions().stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(list);
    }

    // Temporary mapping helpers — replaced by Spring Converters in Step 6
    private Subscription toDomain(SubscriptionRequestDto dto, boolean includeId) {
        User userRef = new User();
        userRef.setId(dto.getUserId());
        return new Subscription(includeId ? dto.getId() : null, userRef, LocalDate.now());
    }

    private SubscriptionResponseDto toDto(Subscription sub) {
        Long userId = Optional.ofNullable(sub.getUser()).map(User::getId).orElse(null);
        String startDate = Optional.ofNullable(sub.getStartDate()).map(LocalDate::toString).orElse(null);
        return new SubscriptionResponseDto(sub.getId(), userId, startDate);
    }
}