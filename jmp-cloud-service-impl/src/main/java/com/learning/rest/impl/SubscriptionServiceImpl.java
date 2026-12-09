package com.learning.rest.impl;

import com.learning.rest.api.SubscriptionService;
import com.learning.rest.api.error.InvalidRequestException;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.Subscription;
import com.learning.rest.domain.User;
import com.learning.rest.impl.repo.SubscriptionRepository;
import com.learning.rest.impl.repo.UserRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    public SubscriptionServiceImpl(
            SubscriptionRepository subscriptionRepository,
            UserRepository userRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public Subscription createSubscription(Subscription subscription) {
        User owner = resolveUser(subscription);
        LocalDate start = Optional.ofNullable(subscription.getStartDate()).orElseGet(LocalDate::now);
        return subscriptionRepository.save(new Subscription(null, owner, start));
    }

    @Override
    @Transactional
    public Subscription updateSubscription(Subscription subscription) {
        Long id = Optional.ofNullable(subscription.getId())
                .orElseThrow(() -> new InvalidRequestException("Subscription id is required for update"));
        Subscription existing = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        existing.setUser(resolveUser(subscription));
        return subscriptionRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteSubscription(Long id) {
        if (!subscriptionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Subscription not found with id: " + id);
        }
        subscriptionRepository.deleteById(id);
    }

    @Override
    public Optional<Subscription> getSubscription(Long id) {
        return subscriptionRepository.findById(id);
    }

    @Override
    public List<Subscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
    }

    private User resolveUser(Subscription subscription) {
        Long userId = Optional.ofNullable(subscription.getUser())
                .map(User::getId)
                .orElseThrow(() -> new InvalidRequestException("userId must not be null"));
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}