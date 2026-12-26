package com.zeeyeh.quyvera.util.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.domain.ref.UserRef;

/**
 * @author Qinloren
 * @date 2026/12/23 10:54
 */

public final class UserRefQuery {

    private UserRefQuery() {
    }

    public static LambdaQueryWrapper<User> build(UserRef ref) {
        LambdaQueryWrapper<User> query =
                new LambdaQueryWrapper<>();

        switch (ref) {
            case UserRef.ByUserId u ->
                    query.eq(User::getId, u.userId());

            case UserRef.ByUsername u ->
                    query.eq(User::getUsername, u.username());

            case UserRef.ByEmail u ->
                    query.eq(User::getEmail, u.email());

            case UserRef.ByPhone u ->
                    query.eq(User::getPhone, u.phone());
            case null, default -> throw new BusinessException(ErrorCode.USER_NOT_SUPPORT_REF);
        }

        return query;
    }
}
