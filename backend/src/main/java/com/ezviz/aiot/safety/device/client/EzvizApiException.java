package com.ezviz.aiot.safety.device.client;

public class EzvizApiException extends RuntimeException {

    private final String apiCode;

    public EzvizApiException(String message) {
        super(message);
        this.apiCode = null;
    }

    public EzvizApiException(String message, Throwable cause) {
        super(message, cause);
        this.apiCode = null;
    }

    public EzvizApiException(String message, String apiCode) {
        super(message);
        this.apiCode = apiCode;
    }

    public String getApiCode() {
        return apiCode;
    }

    public boolean isTokenInvalid() {
        return "10001".equals(apiCode)
                || "10002".equals(apiCode)
                || "10005".equals(apiCode)
                || (getMessage() != null && getMessage().toLowerCase().contains("token"));
    }

    public boolean isAccessCodeRequired() {
        return "60019".equals(apiCode)
                || "60012".equals(apiCode)
                || (getMessage() != null && (
                getMessage().toLowerCase().contains("verifycode")
                        || getMessage().toLowerCase().contains("access code")
                        || getMessage().toLowerCase().contains("encrypt")));
    }
}
