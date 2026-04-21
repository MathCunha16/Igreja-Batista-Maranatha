package br.com.maranatha.adapter.in.web.exception;

public enum ErrorCode {

    // --- Generics ---
    INTERNAL_SERVER_ERROR,
    VALIDATION_ERROR,
    RESOURCE_NOT_FOUND,
    RESOURCE_ALREADY_EXISTS,
    BUSINESS_RULE_VIOLATION,
    FILE_UPLOAD_ERROR,
    QR_CODE_GENERATION_ERROR,
    EXTERNAL_SERVICE_ERROR,
    UNKNOWN_ERROR,

    // --- Auth / Security ---
    INVALID_CREDENTIALS,
    INVALID_TOKEN,
    TOKEN_EXPIRED,
    ACCESS_DENIED
}