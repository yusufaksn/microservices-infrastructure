package com.example.notification.exception

import org.springframework.http.HttpStatus

abstract class AppException(
    val code: String,
    message: String,
    val status: HttpStatus
) : RuntimeException(message)