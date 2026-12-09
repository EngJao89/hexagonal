package com.rootslabs.hexagonal.application.port.out

import com.rootslabs.hexagonal.domain.Message

fun interface MessagePublisher {
	fun publish(message: Message)
}
