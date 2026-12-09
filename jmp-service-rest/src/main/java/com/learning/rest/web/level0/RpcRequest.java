package com.learning.rest.web.level0;

import com.learning.rest.dto.SubscriptionRequestDto;
import com.learning.rest.dto.UserRequestDto;

public class RpcRequest {

    private String action;
    private Long id;
    private UserRequestDto user;
    private SubscriptionRequestDto subscription;

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UserRequestDto getUser() { return user; }
    public void setUser(UserRequestDto user) { this.user = user; }

    public SubscriptionRequestDto getSubscription() { return subscription; }
    public void setSubscription(SubscriptionRequestDto subscription) { this.subscription = subscription; }
}