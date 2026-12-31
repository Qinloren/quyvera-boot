package com.zeeyeh.quyvera.handler;

import cn.hutool.core.util.RandomUtil;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.exceptions.CaptchaVerificationException;
import com.zeeyeh.quyvera.exceptions.EmailCodeException;
import com.zeeyeh.quyvera.exceptions.LoginRateLimitException;
import com.zeeyeh.quyvera.model.domain.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class UnifiedExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(
            BusinessException e
    ) {
        Integer code = e.getCode();
        Result<Void> result = code == null
                ? Result.error(e.getMessage())
                : Result.any(code, e.getMessage(), null);

        return ResponseEntity.ok(result);
    }

    @ExceptionHandler({CaptchaVerificationException.class, EmailCodeException.class})
    public ResponseEntity<Result<Void>> handleVerificationFailure(RuntimeException e) {
        return response(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(AuthenticationServiceException.class)
    public ResponseEntity<Result<Void>> handleAuthenticationService(
            AuthenticationServiceException e
    ) {
        log.error("认证服务异常", e);

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(Result.error("认证服务暂时不可用"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Result<Void>> handleAuthentication(
            AuthenticationException e
    ) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(Result.error("用户标识或密码错误"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Result<Void>> handleAccessDenied(
            AccessDeniedException e
    ) {
        return response(
                HttpStatus.FORBIDDEN,
                "没有访问权限"
        );
    }


    @ExceptionHandler({
            ConstraintViolationException.class,
            IllegalArgumentException.class,
            MethodArgumentTypeMismatchException.class,
            MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<Result<Void>> handleBadRequest(Exception e) {
        log.warn("请求参数校验失败，异常类型: {}", e.getClass().getSimpleName());
        return response(HttpStatus.BAD_REQUEST, "请求参数不合法");
    }

    @ExceptionHandler({
            NoHandlerFoundException.class,
            NoResourceFoundException.class
    })
    public ResponseEntity<Result<Void>> handleNotFound(
            Exception e
    ) {
        return response(
                HttpStatus.NOT_FOUND,
                "请求资源不存在"
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<Void>> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException e
    ) {
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .headers(e.getHeaders())
                .body(Result.error("不支持的请求方法"));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Result<Void>> handleDuplicateKey(
            DuplicateKeyException e
    ) {
        return response(
                HttpStatus.CONFLICT,
                "数据已存在"
        );
    }

    @ExceptionHandler({
            RedisConnectionFailureException.class,
            CannotGetJdbcConnectionException.class
    })
    public ResponseEntity<Result<Void>> handleServiceUnavailable(
            Exception e
    ) {
        log.error("基础设施连接异常", e);

        return response(
                HttpStatus.SERVICE_UNAVAILABLE,
                "服务暂时不可用"
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Result<Void>> handleResponseStatus(
            ResponseStatusException e
    ) {
        return ResponseEntity
                .status(e.getStatusCode())
                .body(Result.error(
                        e.getReason() == null
                                ? "请求失败"
                                : e.getReason()
                ));
    }

    @ExceptionHandler(LoginRateLimitException.class)
    public ResponseEntity<Result<Void>> handleLoginRateLimit(
            LoginRateLimitException e
    ) {
        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .header(
                        HttpHeaders.RETRY_AFTER,
                        String.valueOf(e.getRetryAfterSeconds())
                )
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(Result.error(e.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Result<Void>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException e) {
        return response(HttpStatus.CONTENT_TOO_LARGE, "上传文件大小超过限制");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(
            Exception e,
            HttpServletRequest request
    ) {
        String errorId = RandomUtil.randomNumbers(12);

        log.error(
                "请求异常，URI: {}，错误编号: {}",
                request.getRequestURI(),
                errorId,
                e
        );

        return response(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "服务器内部异常，错误编号：" + errorId
        );
    }

    private ResponseEntity<Result<Void>> response(
            HttpStatus status,
            String message
    ) {
        return ResponseEntity
                .status(status)
                .body(Result.error(message));
    }
}