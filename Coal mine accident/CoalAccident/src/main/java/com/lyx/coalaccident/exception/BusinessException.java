package com.lyx.coalaccident.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private int code = 500;
    public BusinessException(String message) { super(message); }
    public BusinessException(int code, String message) { super(message); this.code = code; }
}
