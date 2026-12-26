package com.zeeyeh.quyvera.util.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.PostType;
import com.zeeyeh.quyvera.model.domain.ref.PostTypeRef;

/**
 * @author Qinloren
 * @date 2026/12/26 13:24
 */
public class PostTypeQuery {
    private PostTypeQuery() {
    }

    public static LambdaQueryWrapper<PostType> build(PostTypeRef ref) {
        LambdaQueryWrapper<PostType> query = new LambdaQueryWrapper<>();
        switch (ref) {
            case PostTypeRef.ByPostTypeId pt -> query.eq(PostType::getId, pt.postTypeId());
            case PostTypeRef.ByPostTypeCode pt -> query.eq(PostType::getCode, pt.code());
            default -> throw new BusinessException(ErrorCode.POST_TYPE_NOT_SUPPORT_REF);
        }
        return query;
    }
}
