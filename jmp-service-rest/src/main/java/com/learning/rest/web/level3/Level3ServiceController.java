package com.learning.rest.web.level3;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import com.learning.rest.api.SubscriptionService;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.Subscription;
import com.learning.rest.dto.SubscriptionRequestDto;
import com.learning.rest.dto.SubscriptionResponseDto;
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
@RequestMapping("/api/v3/subscriptions")
@Tag(name = "Level 3 — Subscriptions (HATEOAS)", description = "Full REST with HTTP verbs, status codes, Location header & hypermedia _links")
public class Level3ServiceController {

    private final SubscriptionService subscriptionService;
    private final ConversionService conversionService;

    public Level3ServiceController(
            SubscriptionService subscriptionService,
            @Qualifier("mvcConversionService") ConversionService conversionService) {
        this.subscriptionService = subscriptionService;
        this.conversionService = conversionService;
    }

    @Operation(summary = "[Level 3] Create subscription and return HATEOAS links + Location header")
    @PostMapping
    public ResponseEntity<EntityModel<SubscriptionResponseDto>> createSubscription(
            @RequestBody SubscriptionRequestDto dto) {
        Subscription toCreate = conversionService.convert(dto, Subscription.class);
        toCreate.setId(null);
        Subscription created = subscriptionService.createSubscription(toCreate);
        EntityModel<SubscriptionResponseDto> model = toModel(created);
        return ResponseEntity
                .created(model.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(model);
    }

    @Operation(summary = "[Level 3] Update subscription and return HATEOAS links")
    @PutMapping
    public ResponseEntity<EntityModel<SubscriptionResponseDto>> updateSubscription(
            @RequestBody SubscriptionRequestDto dto) {
        Subscription toUpdate = conversionService.convert(dto, Subscription.class);
        Subscription updated = subscriptionService.updateSubscription(toUpdate);
        return ResponseEntity.ok(toModel(updated));
    }

    @Operation(summary = "[Level 3] Delete subscription by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "[Level 3] Get subscription by ID with HATEOAS links")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<SubscriptionResponseDto>> getSubscription(@PathVariable Long id) {
        Subscription sub = subscriptionService.getSubscription(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        return ResponseEntity.ok(toModel(sub));
    }

    @Operation(summary = "[Level 3] Get all subscriptions with item & collection HATEOAS links")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<SubscriptionResponseDto>>> getAllSubscription() {
        List<EntityModel<SubscriptionResponseDto>> items = subscriptionService.getAllSubscriptions().stream()
                .map(this::toModel)
                .toList();
        CollectionModel<EntityModel<SubscriptionResponseDto>> collection = CollectionModel.of(
                items,
                linkTo(methodOn(Level3ServiceController.class).getAllSubscription()).withSelfRel()
        );
        return ResponseEntity.ok(collection);
    }

    private EntityModel<SubscriptionResponseDto> toModel(Subscription sub) {
        SubscriptionResponseDto dto = conversionService.convert(sub, SubscriptionResponseDto.class);
        return EntityModel.of(
                dto,
                linkTo(methodOn(Level3ServiceController.class).getSubscription(dto.getId())).withSelfRel(),
                linkTo(methodOn(Level3UserController.class).getUser(dto.getUserId())).withRel("user"),
                linkTo(methodOn(Level3ServiceController.class).getAllSubscription()).withRel("allSubscriptions"),
                linkTo(methodOn(Level3ServiceController.class).updateSubscription(null)).withRel("update"),
                linkTo(methodOn(Level3ServiceController.class).deleteSubscription(dto.getId())).withRel("delete")
        );
    }
}