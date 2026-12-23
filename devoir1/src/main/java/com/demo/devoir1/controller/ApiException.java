package com.demo.devoir1.controller;

import java.util.UUID;
import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
    final HttpStatus status;

    public ApiException(HttpStatus status, String code) {
        super(code);
        this.status = status;
    }

    public static ApiException badBody() {
        return new ApiException(HttpStatus.BAD_REQUEST, "BODY_NOT_VALID");
    }

    public static ApiException badParams() {
        return new ApiException(HttpStatus.BAD_REQUEST, "PARAMS_NOT_VALID");
    }

    public static ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }

    public static String checkId(String id) {
        try {
            String uuid = UUID.fromString(id).toString();
            if (!uuid.equalsIgnoreCase(id)) throw badParams();
            return uuid;
        } catch (IllegalArgumentException e) {
            throw badParams();
        }
    }
}
