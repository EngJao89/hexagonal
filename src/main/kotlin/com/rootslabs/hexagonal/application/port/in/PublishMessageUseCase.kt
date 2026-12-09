package com.rootslabs.hexagonal.application.port.`in`

import com.rootslabs.hexagonal.domain.Message

fun interface PublishMessageUseCase {
	fun publish(payload: String): Message
}
