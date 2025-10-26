package com.longtn.vocab.common;

public enum ConstantResponse {
    SUCCESS(0, true, "Thành công"),
    ERROR(1, false, "Hệ thống bận, xin vui lòng thử lại"),
    VOCABULARY_EXITING(10, false, "Từ mới đã tồn tại");

    private int code;
    private boolean success;
    private String message;

    ConstantResponse(int code, boolean success, String message) {
        this.code = code;
        this.success = success;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
