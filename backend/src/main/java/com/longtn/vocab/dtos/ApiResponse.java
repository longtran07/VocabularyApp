package com.longtn.vocab.dtos;

import com.longtn.vocab.common.ConstantResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ApiResponse<T> {
    @Schema(description = "Mã phản hồi", example = "true")
    private boolean success;

    @Schema(description = "Nội dung thông báo", example = "Thành công")
    private String message;

    @Schema(description = "Mã lỗi", example = "1")
    private int code;

    private T data;

    public ApiResponse(int code, boolean success, String message, T data) {
        this.code = code;
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public ApiResponse(ConstantResponse constantResponse, T data    ) {
        this.data = data;
        this.success = constantResponse.isSuccess();
        this.message = constantResponse.getMessage();
        this.code = constantResponse.getCode();
    }

    public ApiResponse() {
    }

}
