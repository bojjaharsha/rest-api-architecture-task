package com.learning.rest.web.converter;

import com.learning.rest.domain.Subscription;
import com.learning.rest.domain.User;
import com.learning.rest.dto.SubscriptionRequestDto;
import java.time.LocalDate;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionRequestDtoToSubscriptionConverter
        implements Converter<SubscriptionRequestDto, Subscription> {

    @Override
    public Subscription convert(SubscriptionRequestDto source) {
        User userRef = new User();
        userRef.setId(source.getUserId());
        return new Subscription(source.getId(), userRef, LocalDate.now());
    }
}