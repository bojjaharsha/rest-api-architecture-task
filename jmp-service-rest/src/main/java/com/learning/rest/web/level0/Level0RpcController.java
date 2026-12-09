package com.learning.rest.web.level0;

import com.learning.rest.api.SubscriptionService;
import com.learning.rest.api.UserService;
import com.learning.rest.api.error.InvalidRequestException;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.Subscription;
import com.learning.rest.domain.User;
import com.learning.rest.dto.SubscriptionResponseDto;
import com.learning.rest.dto.UserResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.convert.ConversionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v0/rpc")
@Tag(name = "Level 0 — RPC / POX", description = "Single URI, single HTTP verb (POST), always returns 200 OK")
public class Level0RpcController {

    private final UserService userService;
    private final SubscriptionService subscriptionService;
    private final ConversionService conversionService;

    public Level0RpcController(
            UserService userService,
            SubscriptionService subscriptionService,
            @Qualifier("mvcConversionService") ConversionService conversionService) {
        this.userService = userService;
        this.subscriptionService = subscriptionService;
        this.conversionService = conversionService;
    }

    @Operation(
            summary = "Execute any user or subscription action over a single RPC endpoint",
            description = "Supported actions: createUser, updateUser, deleteUser, getUser, getAllUsers, "
                    + "createSubscription, updateSubscription, deleteSubscription, getSubscription, getAllSubscriptions"
    )
    @PostMapping
    public ResponseEntity<RpcResponse> execute(@RequestBody RpcRequest req) {
        try {
            if (req.getAction() == null || req.getAction().isBlank()) {
                return ResponseEntity.ok(RpcResponse.error("action is required"));
            }
            Object result = switch (req.getAction()) {
                case "createUser" -> {
                    User u = conversionService.convert(req.getUser(), User.class);
                    u.setId(null);
                    yield conversionService.convert(userService.createUser(u), UserResponseDto.class);
                }
                case "updateUser" -> {
                    User u = conversionService.convert(req.getUser(), User.class);
                    yield conversionService.convert(userService.updateUser(u), UserResponseDto.class);
                }
                case "deleteUser" -> {
                    userService.deleteUser(req.getId());
                    yield "Deleted user " + req.getId();
                }
                case "getUser" -> userService.getUser(req.getId())
                        .map(u -> conversionService.convert(u, UserResponseDto.class))
                        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + req.getId()));
                case "getAllUsers" -> userService.getAllUsers().stream()
                        .map(u -> conversionService.convert(u, UserResponseDto.class))
                        .toList();
                case "createSubscription" -> {
                    Subscription s = conversionService.convert(req.getSubscription(), Subscription.class);
                    s.setId(null);
                    yield conversionService.convert(
                            subscriptionService.createSubscription(s), SubscriptionResponseDto.class);
                }
                case "updateSubscription" -> {
                    Subscription s = conversionService.convert(req.getSubscription(), Subscription.class);
                    yield conversionService.convert(
                            subscriptionService.updateSubscription(s), SubscriptionResponseDto.class);
                }
                case "deleteSubscription" -> {
                    subscriptionService.deleteSubscription(req.getId());
                    yield "Deleted subscription " + req.getId();
                }
                case "getSubscription" -> subscriptionService.getSubscription(req.getId())
                        .map(s -> conversionService.convert(s, SubscriptionResponseDto.class))
                        .orElseThrow(() -> new ResourceNotFoundException("Subscription not found: " + req.getId()));
                case "getAllSubscriptions" -> subscriptionService.getAllSubscriptions().stream()
                        .map(s -> conversionService.convert(s, SubscriptionResponseDto.class))
                        .toList();
                default -> throw new InvalidRequestException("Unknown action: " + req.getAction());
            };
            return ResponseEntity.ok(RpcResponse.ok(result));
        } catch (RuntimeException ex) {
            // Level 0 intentionally tunnels errors inside HTTP 200 OK
            return ResponseEntity.ok(RpcResponse.error(ex.getMessage()));
        }
    }
}