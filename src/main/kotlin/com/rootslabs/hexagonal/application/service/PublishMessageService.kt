package com.rootslabs.hexagonal.application.service

import com.rootslabs.hexagonal.application.port.`in`.PublishMessageUseCase
import com.rootslabs.hexagonal.application.port.out.MessagePublisher
import com.rootslabs.hexagonal.domain.Message
import org.springframework.stereotype.Service

@Service
class PublishMessageService(
	private val messagePublisher: MessagePublisher,
) : PublishMessageUseCase {

	override fun publish(payload: String): Message {
		require(payload.isNotBlank()) { "payload must not be blank" }
		val message = Message(payload = payload.trim())
		messagePublisher.publish(message)
		return message
	}
}
