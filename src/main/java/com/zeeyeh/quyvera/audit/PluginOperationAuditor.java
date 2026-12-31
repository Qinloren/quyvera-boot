package com.zeeyeh.quyvera.audit;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.convert.PluginExceptionConverter;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.dto.plugins.PluginLogCreateDto;
import com.zeeyeh.quyvera.model.enums.PluginLogLevel;
import com.zeeyeh.quyvera.model.enums.PluginLogSource;
import com.zeeyeh.quyvera.model.enums.PluginLogType;
import com.zeeyeh.quyvera.plugin.sdk.logging.PluginLogContext;
import com.zeeyeh.quyvera.service.PluginLogService;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * 插件管理操作审计组件。
 * @author Qinloren
 * @date 2026/12/31 13:14
 */
@Slf4j
@Component
public class PluginOperationAuditor {

    private static final int MAX_STACK_TRACE_LENGTH = 65536;
    private static final int MAX_ERROR_NODES = 12;
    private final PluginLogService pluginLogService;
    private final AtomicLong auditFailureCount = new AtomicLong();

    public PluginOperationAuditor(PluginLogService pluginLogService) {
        this.pluginLogService = pluginLogService;
    }

    /**
     * 执行具有返回值的插件管理操作。
     *
     * @param context 操作上下文
     * @param operation 插件管理操作
     * @param <T> 返回值类型
     * @return 操作结果
     */
    public <T> T execute(OperationContext context, Supplier<T> operation) {
        long startTime = System.nanoTime();
        try (PluginLogContext.Scope scope = PluginLogContext.open(context.getTraceId(), context.getOperatorId())) {
            T result;
            try {
                result = operation.get();
            } catch (RuntimeException | LinkageError failure) {
                writeSafely(context, startTime, failure);
                throw failure;
            }
            writeSafely(context, startTime, null);
            return result;
        }
    }

    /**
     * 执行无返回值的插件管理操作。
     *
     * @param context 操作上下文
     * @param operation 插件管理操作
     */
    public void execute(OperationContext context, Runnable operation) {
        execute(context, () -> {
            operation.run();
            return null;
        });
    }

    /**
     * 安全写入操作审计日志。
     *
     * @param context 操作上下文
     * @param startTime 操作开始时间
     * @param failure 操作异常
     */
    private void writeSafely(OperationContext context, long startTime, Throwable failure) {
        try {
            long duration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);
            PluginLogCreateDto dto = buildLog(context, duration, failure);
            pluginLogService.createLog(dto);
        } catch (RuntimeException | LinkageError logFailure) {
            if (failure != null && failure != logFailure) {
                failure.addSuppressed(logFailure);
            }
            auditFailureCount.incrementAndGet();
            log.error("插件审计日志写入失败，pluginId={}, type={}, traceId={}, errorType={}", context.getPluginId(), context.getType(), context.getTraceId(), logFailure.getClass().getName());
        }
    }

    /**
     * 获取管理操作审计写入失败次数。
     *
     * @return 累计失败次数
     */
    public long getAuditFailureCount() {
        return auditFailureCount.get();
    }

    /**
     * 构建插件管理操作审计日志。
     *
     * @param context 操作上下文
     * @param duration 操作耗时
     * @param failure 操作异常
     * @return 日志创建参数
     */
    private PluginLogCreateDto buildLog(OperationContext context, long duration, Throwable failure) {
        boolean success = failure == null;
        JSONObject metadata = new JSONObject();
        String message = context.getOperationName() + (success ? "成功" : "失败");
        if (!success) {
            message += "：" + recordFailure(metadata, failure);
        }
        return PluginLogCreateDto.builder()
                .pluginId(context.getPluginId())
                .pluginVersion(context.getPluginVersion())
                .source(PluginLogSource.MANAGEMENT)
                .type(context.getType())
                .level(success ? PluginLogLevel.INFO : PluginLogLevel.ERROR)
                .message(message)
                .stackTrace(buildStackTrace(failure))
                .operatorId(context.getOperatorId())
                .success(success)
                .duration(duration)
                .traceId(context.getTraceId())
                .metadata(metadata)
                .build();
    }

    /**
     * 保存安全的错误提示及结构化错误链，不记录原始异常消息。
     */
    private String recordFailure(JSONObject metadata, Throwable failure) {
        metadata.put("exceptionType", failure.getClass().getName());
        ErrorCode businessCode = findBusinessCode(failure);
        if (businessCode != null) {
            metadata.put("errorCode", businessCode.getCode());
            metadata.put("errorName", businessCode.name());
        } else if (failure instanceof BusinessException exception && exception.getCode() != null) {
            metadata.put("errorCode", exception.getCode());
        }

        Throwable primary = failure instanceof BusinessException ? failure.getCause() : failure;
        var framework = PluginExceptionConverter.describe(primary);
        if (framework != null) {
            metadata.put("frameworkSource", framework.source());
            metadata.put("frameworkErrorCode", framework.code());
        }
        JSONArray errors = collectFrameworkErrors(failure);
        if (!errors.isEmpty()) {
            metadata.put("frameworkErrors", errors);
        }
        String reason = businessCode == null ? "操作异常，请查看诊断日志" : businessCode.getKey();
        metadata.put("errorMessage", reason);
        return reason;
    }

    private ErrorCode findBusinessCode(Throwable failure) {
        if (failure instanceof BusinessException exception) {
            for (ErrorCode code : ErrorCode.values()) {
                if (Objects.equals(code.getCode(), exception.getCode())) {
                    return code;
                }
            }
            return null;
        }
        var framework = PluginExceptionConverter.describe(failure);
        return framework == null ? null : framework.businessCode();
    }

    /**
     * 有界遍历cause和suppressed，保留清理及回滚错误码。
     */
    private JSONArray collectFrameworkErrors(Throwable failure) {
        JSONArray errors = new JSONArray();
        Deque<Throwable> pending = new ArrayDeque<>();
        Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        enqueueFailure(pending, visited, failure);
        while (!pending.isEmpty()) {
            Throwable current = pending.removeFirst();
            var framework = PluginExceptionConverter.describe(current);
            if (framework != null) {
                JSONObject item = new JSONObject();
                item.put("source", framework.source());
                item.put("code", framework.code());
                item.put("businessCode", framework.businessCode().getCode());
                item.put("message", framework.businessCode().getKey());
                errors.add(item);
            }
            enqueueFailure(pending, visited, current.getCause());
            for (Throwable suppressed : current.getSuppressed()) {
                if (visited.size() >= MAX_ERROR_NODES) {
                    break;
                }
                enqueueFailure(pending, visited, suppressed);
            }
        }
        return errors;
    }

    private void enqueueFailure(Deque<Throwable> pending, Set<Throwable> visited, Throwable failure) {
        if (failure != null && visited.size() < MAX_ERROR_NODES && visited.add(failure)) {
            pending.addLast(failure);
        }
    }

    /**
     * 构建不包含原始异常消息的异常堆栈。
     *
     * @param failure 操作异常
     * @return 异常堆栈
     */
    private String buildStackTrace(Throwable failure) {
        if (failure == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        Throwable current = failure;
        for (int depth = 0; current != null && depth < 8; depth++) {
            if (depth > 0) {
                builder.append("Caused by: ");
            }
            builder.append(current.getClass().getName()).append('\n');
            for (StackTraceElement element : current.getStackTrace()) {
                builder.append("\tat ").append(element).append('\n');
                if (builder.length() >= MAX_STACK_TRACE_LENGTH) {
                    return builder.substring(0, MAX_STACK_TRACE_LENGTH);
                }
            }
            current = current.getCause();
        }
        return builder.substring(0, Math.min(builder.length(), MAX_STACK_TRACE_LENGTH));
    }

    /**
     * 插件操作审计上下文。
     */
    @Getter
    public static final class OperationContext {

        private final String traceId = UUID.randomUUID().toString();

        private final PluginLogType type;

        private final Long operatorId;

        private final String operationName;

        @Setter
        private String pluginId;

        @Setter
        private String pluginVersion;

        public OperationContext(PluginLogType type, Long operatorId, String pluginId, String operationName) {
            this.type = type;
            this.operatorId = operatorId;
            this.pluginId = pluginId;
            this.operationName = operationName;
        }
    }
}