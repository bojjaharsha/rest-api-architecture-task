package com.learning.rest.web.converter;

import com.learning.rest.domain.User;
import com.learning.rest.dto.UserResponseDto;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class UserToUserResponseDtoConverter implements Converter<User, UserResponseDto> {

    @Override
    public UserResponseDto convert(User source) {
        String birthday = Optional.ofNullable(source.getBirthday())
                .map(LocalDate::toString)
                .orElse(null);
        return new UserResponseDto(source.getId(), source.getName(), source.getSurname(), birthday);
    }
}