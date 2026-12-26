package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.domain.ref.UserRef;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * 用户标识转换器
 * @author Qinloren
 * @date 2026/12/21 15:17
 */
@Component
public class UserRefConverter implements Converter<String, UserRef> {
    @Override
    public UserRef convert(String source) {
        return UserRef.parse(source);
    }
}
