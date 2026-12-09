package com.learning.rest.impl;

import com.learning.rest.api.SubscriptionService;
import com.learning.rest.api.UserService;
import com.learning.rest.api.error.InvalidRequestException;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.Subscription;
import com.learning.rest.domain.User;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    private final Map<Long, Subscription> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1L);
    private final UserService userService;

    public SubscriptionServiceImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public Subscription createSubscription(Subscription subscription) {
        User owner = resolveUser(subscription);
        long generatedId = idSequence.getAndIncrement();
        LocalDate start = Optional.ofNullable(subscription.getStartDate()).orElseGet(LocalDate::now);
        Subscription saved = new Subscription(generatedId, owner, start);
        storage.put(generatedId, saved);
        return saved;
    }

    @Override
    public Subscription updateSubscription(Subscription subscription) {
        Long id = Optional.ofNullable(subscription.getId())
                .orElseThrow(() -> new InvalidRequestException("Subscription id is required for update"));
        Subscription existing = Optional.ofNullable(storage.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        User owner = resolveUser(subscription);
        Subscription updated = new Subscription(id, owner, existing.getStartDate());
        storage.put(id, updated);
        return updated;
    }

    @Override
    public void deleteSubscription(Long id) {
        Optional.ofNullable(storage.remove(id))
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
    }

    @Override
    public Optional<Subscription> getSubscription(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Subscription> getAllSubscriptions() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Subscription::getId))
                .toList();
    }

    private User resolveUser(Subscription subscription) {
        Long userId = Optional.ofNullable(subscription.getUser())
                .map(User::getId)
                .orElseThrow(() -> new InvalidRequestException("userId must not be null"));
        return userService.getUser(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}