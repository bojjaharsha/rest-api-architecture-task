package com.learning.rest.impl;

import com.learning.rest.api.UserService;
import com.learning.rest.api.error.InvalidRequestException;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.User;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final Map<Long, User> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1L);

    @Override
    public User createUser(User user) {
        long generatedId = idSequence.getAndIncrement();
        User saved = new User(generatedId, user.getName(), user.getSurname(), user.getBirthday());
        storage.put(generatedId, saved);
        return saved;
    }

    @Override
    public User updateUser(User user) {
        Long id = Optional.ofNullable(user.getId())
                .orElseThrow(() -> new InvalidRequestException("User id is required for update"));
        if (!storage.containsKey(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        User updated = new User(id, user.getName(), user.getSurname(), user.getBirthday());
        storage.put(id, updated);
        return updated;
    }

    @Override
    public void deleteUser(Long id) {
        Optional.ofNullable(storage.remove(id))
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    public Optional<User> getUser(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<User> getAllUsers() {
        return storage.values().stream()
                .sorted(Comparator.comparing(User::getId))
                .toList();
    }
}