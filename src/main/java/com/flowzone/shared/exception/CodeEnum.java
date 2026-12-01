package com.flowzone.shared.exception;

import org.springframework.http.HttpStatusCode;

public interface CodeEnum {
    int getCode();
    String getMessage();
    HttpStatusCode getHttpStatusCode();
}
