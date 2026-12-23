package com.zeeyeh.quyvera.handler;

import com.zeeyeh.quyvera.annotations.SkipResultDecorate;
import com.zeeyeh.quyvera.annotations.SkipResultWrapper;
import com.zeeyeh.quyvera.model.domain.Result;
import com.zeeyeh.quyvera.security.decorate.PayloadDecorator;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import tools.jackson.databind.JsonNode;

import java.lang.annotation.Annotation;

/**
 * 统一响应结果处理
 * @author Qinloren
 * @date 2026/12/22 00:32
 */
@RestControllerAdvice
@RequiredArgsConstructor
public class UnifiedResponseHandler implements ResponseBodyAdvice<Object> {
    private final PayloadDecorator payloadDecorator;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return payloadDecorator.supports(converterType);
    }

    @Override
    public @Nullable Object beforeBodyWrite(@Nullable Object body, MethodParameter returnType, MediaType selectedContentType, Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request, ServerHttpResponse response) {
        if (!(body instanceof Result<?>) && !Result.class.isAssignableFrom(returnType.getParameterType()) && !hasAnnotation(SkipResultWrapper.class, returnType)) {
            body = Result.success(body);
        }

        if (hasAnnotation(SkipResultDecorate.class, returnType)) {
            return body;
        }
        JsonNode decorated = payloadDecorator.decorate(body);
        return decorated != null ? decorated : body;
    }

    /**
     * 校验方法获取所在类上是否存在指定注解
     * @param annotationType 注解类
     * @param returnType 返回类型
     * @return 是否存在
     */
    private boolean hasAnnotation(Class<? extends Annotation> annotationType, MethodParameter returnType) {
        return returnType.hasMethodAnnotation(annotationType) || AnnotatedElementUtils.hasAnnotation(returnType.getContainingClass(), annotationType);
    }
}
