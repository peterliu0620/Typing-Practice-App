package com.typing.common;

/**
 * 业务异常：抛出后由全局异常处理器转为 4xx/5xx 响应
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        super(message);
        this.code = 400;
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
