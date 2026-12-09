package com.learning.rest.web.level1;

import com.learning.rest.api.SubscriptionService;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.Subscription;
import com.learning.rest.dto.SubscriptionRequestDto;
import com.learning.rest.dto.SubscriptionResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.convert.ConversionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/subscriptions")
@Tag(name = "Level 1 — Subscriptions (Resources)", description = "Separate resource URIs, but still uses only POST and 200 OK")
public class Level1ServiceController {

    private final SubscriptionService subscriptionService;
    private final ConversionService conversionService;

    public Level1ServiceController(
            SubscriptionService subscriptionService,
            @Qualifier("mvcConversionService") ConversionService conversionService) {
        this.subscriptionService = subscriptionService;
        this.conversionService = conversionService;
    }

    @Operation(summary = "[Level 1] Create subscription via POST")
    @PostMapping("/create")
    public ResponseEntity<SubscriptionResponseDto> createSubscription(@RequestBody SubscriptionRequestDto dto) {
        Subscription s = conversionService.convert(dto, Subscription.class);
        s.setId(null);
        return ResponseEntity.ok(
                conversionService.convert(subscriptionService.createSubscription(s), SubscriptionResponseDto.class));
    }

    @Operation(summary = "[Level 1] Update subscription via POST")
    @PostMapping("/update")
    public ResponseEntity<SubscriptionResponseDto> updateSubscription(@RequestBody SubscriptionRequestDto dto) {
        Subscription s = conversionService.convert(dto, Subscription.class);
        return ResponseEntity.ok(
                conversionService.convert(subscriptionService.updateSubscription(s), SubscriptionResponseDto.class));
    }

    @Operation(summary = "[Level 1] Delete subscription via POST")
    @PostMapping("/{id}/delete")
    public ResponseEntity<Map<String, String>> deleteSubscription(@PathVariable Long id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.ok(Map.of("result", "Subscription " + id + " deleted"));
    }

    @Operation(summary = "[Level 1] Get single subscription via POST")
    @PostMapping("/{id}/get")
    public ResponseEntity<SubscriptionResponseDto> getSubscription(@PathVariable Long id) {
        Subscription s = subscriptionService.getSubscription(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        return ResponseEntity.ok(conversionService.convert(s, SubscriptionResponseDto.class));
    }

    @Operation(summary = "[Level 1] Get all subscriptions via POST")
    @PostMapping("/all")
    public ResponseEntity<List<SubscriptionResponseDto>> getAllSubscription() {
        List<SubscriptionResponseDto> list = subscriptionService.getAllSubscriptions().stream()
                .map(s -> conversionService.convert(s, SubscriptionResponseDto.class))
                .toList();
        return ResponseEntity.ok(list);
    }
}