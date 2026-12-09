package com.learning.rest.web.converter;

import com.learning.rest.domain.Subscription;
import com.learning.rest.domain.User;
import com.learning.rest.dto.SubscriptionResponseDto;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionToSubscriptionResponseDtoConverter
        implements Converter<Subscription, SubscriptionResponseDto> {

    @Override
    public SubscriptionResponseDto convert(Subscription source) {
        Long userId = Optional.ofNullable(source.getUser()).map(User::getId).orElse(null);
        String startDate = Optional.ofNullable(source.getStartDate()).map(LocalDate::toString).orElse(null);
        return new SubscriptionResponseDto(source.getId(), userId, startDate);
    }
}