package com.ezviz.aiot.safety.aimodel;

/**
 * AI 模型服务异常
 */
public class AiModelException extends RuntimeException {

    public AiModelException(String message) {
        super(message);
    }

    public AiModelException(String message, Throwable cause) {
        super(message, cause);
    }
}
