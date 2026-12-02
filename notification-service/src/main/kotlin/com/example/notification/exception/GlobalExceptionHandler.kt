package com.example.notification.exception

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(AppException::class)
    fun handleAppException(ex: AppException) =
        ResponseEntity.status(ex.status).body(
            ApiErrorResponse(
                code = ex.code,
                message = ex.message ?: "Application error"
            )
        )

    @ExceptionHandler(Exception::class)
    fun handleException(ex: Exception) =
        ResponseEntity.internalServerError().body(
            ApiErrorResponse(
                code = "INTERNAL_SERVER_ERROR",
                message = "An unexpected error occurred"
            )
        )
}