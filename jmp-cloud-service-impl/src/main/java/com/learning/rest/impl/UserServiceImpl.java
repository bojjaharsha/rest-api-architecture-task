package com.learning.rest.impl;

import com.learning.rest.api.UserService;
import com.learning.rest.api.error.InvalidRequestException;
import com.learning.rest.api.error.ResourceNotFoundException;
import com.learning.rest.domain.User;
import com.learning.rest.impl.repo.SubscriptionRepository;
import com.learning.rest.impl.repo.UserRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;

    public UserServiceImpl(UserRepository userRepository, SubscriptionRepository subscriptionRepository) {
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    @Transactional
    public User createUser(User user) {
        user.setId(null); // guarantee SQL INSERT
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User updateUser(User user) {
        Long id = Optional.ofNullable(user.getId())
                .orElseThrow(() -> new InvalidRequestException("User id is required for update"));
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        existing.setName(user.getName());
        existing.setSurname(user.getSurname());
        existing.setBirthday(user.getBirthday());
        return userRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        subscriptionRepository.deleteByUserId(id);
        userRepository.deleteById(id);
    }

    @Override
    public Optional<User> getUser(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}