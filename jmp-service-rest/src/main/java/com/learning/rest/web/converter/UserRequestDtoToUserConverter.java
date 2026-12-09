package com.learning.rest.web.converter;

import com.learning.rest.domain.User;
import com.learning.rest.dto.UserRequestDto;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class UserRequestDtoToUserConverter implements Converter<UserRequestDto, User> {

    @Override
    public User convert(UserRequestDto source) {
        LocalDate birthday = Optional.ofNullable(source.getBirthday())
                .filter(s -> !s.isBlank())
                .map(LocalDate::parse)
                .orElse(null);
        return new User(source.getId(), source.getName(), source.getSurname(), birthday);
    }
}